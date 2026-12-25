package com.typecoh.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.typecoh.gateway.constant.GatewayConstants;
import com.typecoh.gateway.properties.GatewayRateLimitProperties;
import com.typecoh.model.api.response.ApiResult;
import com.typecoh.model.constants.HeadConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Redis 令牌桶限流：认证之后按 IP / 用户 / 接口维度限流，超限返回 429 + ApiResult。
 *
 * @author Typecoh
 */
@Slf4j
public class RateLimitGlobalFilter implements GlobalFilter, Ordered {
    private static final String TOO_MANY_REQUESTS_CODE = "TOO_MANY_REQUESTS";
    private static final String TOO_MANY_REQUESTS_MSG = "请求过于频繁，请稍后重试";
    private final ReactiveStringRedisTemplate redisTemplate;
    private final RedisScript<List> tokenBucketScript;
    private final GatewayRateLimitProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RateLimitGlobalFilter(ReactiveStringRedisTemplate redisTemplate, RedisScript<List> tokenBucketScript, GatewayRateLimitProperties properties) {
        this.redisTemplate = redisTemplate;
        this.tokenBucketScript = tokenBucketScript;
        this.properties = properties;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!properties.isEnabled()) {
            return chain.filter(exchange);
        }
        String path = exchange.getRequest().getURI().getPath();
        // 后续通过注解实现
        if (properties.getExcludePaths() != null && properties.getExcludePaths().contains(path)) {
            return chain.filter(exchange);
        }
        if (properties.getReplenishRate() <= 0 || properties.getBurstCapacity() <= 0) {
            log.warn("[gateway][rate-limit] 限流参数非法(rate={}, capacity={}), 直接放行", properties.getReplenishRate(), properties.getBurstCapacity());
            return chain.filter(exchange);
        }

        String dimension = normalizeDimension(properties.getDimension());
        String key = properties.getKeyPrefix() + ":" + dimension + ":" + resolveIdentity(exchange, dimension);
        long now = System.currentTimeMillis();

        // 只捕获 Redis 执行异常，避免把下游 chain.filter 的异常误当成限流故障
        return redisTemplate.execute(
                        tokenBucketScript,
                        List.of(key),
                        List.of(String.valueOf(properties.getReplenishRate()), String.valueOf(properties.getBurstCapacity()), String.valueOf(now), "1")
                )
                .next()
                .map(this::toDecision)
                .onErrorResume(e -> {
                    log.warn("[gateway][rate-limit] Redis 异常, 放行, key={}, err={}", key, e.getMessage());
                    return Mono.just(new Decision(true, 0L));
                })
                .flatMap(decision -> {
                    if (decision.allowed()) {
                        return chain.filter(exchange);
                    }
                    log.warn("[gateway][rate-limit] 限流拒绝, key={}, path={}, retryAfterMs={}",
                            key, path, decision.retryAfterMs());
                    return writeTooManyRequests(exchange, decision.retryAfterMs());
                });
    }

    private Decision toDecision(List<?> result) {
        if (result == null || result.size() < 2) {
            return new Decision(true, 0L);
        }
        Number allowed = (Number) result.get(0);
        Number retryAfterMs = (Number) result.get(1);
        return new Decision(allowed != null && allowed.longValue() == 1L,
                retryAfterMs == null ? 0L : retryAfterMs.longValue());
    }

    /**
     * 匹配限流维度：ip | user | api，默认 ip
     *
     * @param dimension
     * @return
     */
    private String normalizeDimension(String dimension) {
        if ("user".equalsIgnoreCase(dimension)) {
            return "user";
        }
        if ("api".equalsIgnoreCase(dimension)) {
            return "api";
        }
        return "ip";
    }

    private String resolveIdentity(ServerWebExchange exchange, String dimension) {
        ServerHttpRequest request = exchange.getRequest();
        if ("user".equals(dimension)) {
            String userNo = request.getHeaders().getFirst(HeadConstants.USER_NO);
            if (StringUtils.hasText(userNo)) {
                return "u:" + userNo;
            }
            return "ip:" + resolveIp(request);
        }
        if ("api".equals(dimension)) {
            return "api:" + request.getURI().getPath();
        }
        return "ip:" + resolveIp(request);
    }

    private String resolveIp(ServerHttpRequest request) {
        String xff = request.getHeaders().getFirst("X-Forwarded-For");
        if (StringUtils.hasText(xff)) {
            String first = xff.split(",")[0].trim();
            if (StringUtils.hasText(first)) {
                return first;
            }
        }
        InetSocketAddress remote = request.getRemoteAddress();
        if (remote == null) {
            return "unknown";
        }
        if (remote.getAddress() != null) {
            return remote.getAddress().getHostAddress();
        }
        return StringUtils.hasText(remote.getHostString()) ? remote.getHostString() : "unknown";
    }

    private Mono<Void> writeTooManyRequests(ServerWebExchange exchange, long retryAfterMs) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().set(HttpHeaders.RETRY_AFTER, String.valueOf(Math.max(1L, (retryAfterMs + 999) / 1000)));

        ApiResult<Void> body = ApiResult.error(TOO_MANY_REQUESTS_CODE, TOO_MANY_REQUESTS_MSG);
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (Exception e) {
            bytes = ("{\"code\":\"" + TOO_MANY_REQUESTS_CODE + "\",\"message\":\""
                    + TOO_MANY_REQUESTS_MSG + "\",\"data\":null}").getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return GatewayConstants.RATE_LIMIT_GLOBAL_FILTER_ORDER;
    }

    private record Decision(boolean allowed, long retryAfterMs) {
    }
}
