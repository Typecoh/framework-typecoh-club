package com.typecoh.gateway.whitelist;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.typecoh.common.whitelist.WhitelistRedisKeys;
import com.typecoh.gateway.properties.GatewayWhitelistProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 网关白名单提供者：定时从 Redis 拉取白名单路径并缓存到内存。
 *
 * @author Typecoh
 */
@Slf4j
public class RedisWhitelistProvider {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> LIST_STRING = new TypeReference<List<String>>() {};
    private final ReactiveStringRedisTemplate redisTemplate;
    private final GatewayWhitelistProperties properties;
    private final AtomicReference<Set<String>> whitelistCache = new AtomicReference<>(new LinkedHashSet<>());
    private final ScheduledExecutorService scheduler = new ScheduledThreadPoolExecutor(1, r -> {
        Thread t = new Thread(r, "whitelist-refresh");
        t.setDaemon(true);
        return t;
    });

    public RedisWhitelistProvider(ReactiveStringRedisTemplate redisTemplate,GatewayWhitelistProperties properties) {
        this.redisTemplate = redisTemplate;
        this.properties = properties;
    }

    @PostConstruct
    public void init() {
        refreshCache();
        long interval = Math.max(1000L, properties.getRefreshIntervalMs());
        scheduler.scheduleWithFixedDelay(this::refreshCache, interval, interval, TimeUnit.MILLISECONDS);
        log.info("[gateway][whitelist] 启动定时刷新, intervalMs={}, userKey={}, adminKey={}, prefix={}",
                interval, userHashKey(), adminHashKey(), properties.getKeyPrefix());
    }

    @PreDestroy
    public void destroy() {
        scheduler.shutdownNow();
    }

    /**
     * 定时刷新：HGETALL 两个 Hash，合并各服务路径为去重后的 Set，写入缓存。
     */
    public void refreshCache() {
        try {
            List<String> paths = new ArrayList<>();
            if (!properties.getStaticFallback().isEmpty()) {
                paths.addAll(properties.getStaticFallback());
            }

            List<String> fromRedis = Flux.merge(userHashEntries(), adminHashEntries())
                    .collectList()
                    .block();

            if (fromRedis != null) {
                if (fromRedis.isEmpty()) {
                    log.warn("[gateway][whitelist] 拉取结果为空，保留上一轮缓存({}条)", whitelistCache.get().size());
                    return;
                }
                paths.addAll(fromRedis);
            } else {
                log.warn("[gateway][whitelist] Redis 返回 null，保留上一轮缓存");
                return;
            }

            whitelistCache.set(new LinkedHashSet<>(paths));
            log.info("[gateway][whitelist] 刷新完成, 路径总数={}", whitelistCache.get().size());
        } catch (Exception e) {
            log.warn("[gateway][whitelist] Redis 异常，保留上一轮缓存({}条): {}", whitelistCache.get().size(), e.getMessage());
        }
    }

    private Flux<String> userHashEntries() {
        return fetchHash(userHashKey());
    }

    private Flux<String> adminHashEntries() {
        return fetchHash(adminHashKey());
    }

    private Flux<String> fetchHash(String hashKey) {
        return redisTemplate.opsForHash().entries(hashKey)
                .flatMap(entry -> {
                    Object value = entry.getValue();
                    if (!(value instanceof String json)) {
                        return Flux.empty();
                    }
                    List<String> list = deserializePaths(json);
                    return Flux.fromIterable(list);
                });
    }

    private List<String> deserializePaths(String json) {
        try {
            List<String> list = MAPPER.readValue(json, LIST_STRING);
            if (list == null) {
                return new ArrayList<>();
            }
            List<String> result = new ArrayList<>();
            for (String p : list) {
                if (StringUtils.hasText(p)) {
                    result.add(p.trim());
                }
            }
            return result;
        } catch (Exception e) {
            log.warn("[gateway][whitelist] 白名单 JSON 解析失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private String userHashKey() {
        return buildKey(properties.getKeyPrefix(), WhitelistRedisKeys.USER_WHITE_LIST);
    }

    private String adminHashKey() {
        return buildKey(properties.getKeyPrefix(), WhitelistRedisKeys.ADMIN_GATEWAY_KEY);
    }

    private static String buildKey(String prefix, String key) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return key;
        }
        return prefix.trim() + ":" + key;
    }

    /**
     * 请求热路径读取：返回当前缓存的不可变白名单集合。
     */
    public Set<String> getWhitelist() {
        return whitelistCache.get();
    }
}
