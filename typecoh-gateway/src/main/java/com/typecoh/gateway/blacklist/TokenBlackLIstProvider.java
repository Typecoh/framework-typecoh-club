package com.typecoh.gateway.blacklist;

import com.typecoh.common.redis.utils.StringRedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

/**
 * Token 黑名单校验器。
 *
 * @author Typecoh
 */
@Slf4j
public class TokenBlackLIstProvider {

    private final String blacklistKey;

    private final StringRedisUtil stringRedisUtil;

    public TokenBlackLIstProvider(
            String keyPrefix,
            String blacklistKeySuffix, StringRedisUtil stringRedisUtil) {
        this.stringRedisUtil = stringRedisUtil;
        this.blacklistKey = buildKey(keyPrefix, blacklistKeySuffix);
    }

    /**
     * 查询黑名单原因码，未命中或异常返回 empty。
     */
    public Mono<Byte> getBlacklistReason(String tokenId) {
        if (!StringUtils.hasText(tokenId)) {
            return Mono.empty();
        }
        return stringRedisUtil.hGetReactive(blacklistKey, tokenId)
                .flatMap(value -> {
                    try {
                        return Mono.just(Byte.valueOf(value));
                    } catch (NumberFormatException e) {
                        log.warn("[gateway][auth] 黑名单原因码非数字, tokenId={}, value={}", tokenId, value);
                        return Mono.empty();
                    }
                })
                .onErrorResume(e -> {
                    log.warn("[gateway][auth] 黑名单查询异常, tokenId={}, key={}: {}", tokenId, blacklistKey, e.getMessage());
                    return Mono.empty();
                });
    }

    private static String buildKey(String prefix, String key) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return key;
        }
        return prefix.trim() + ":" + key;
    }
}
