package com.typecoh.user.infrastructure.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * Token 黑名单 Redis Hash 配置，需与网关 typecoh.gateway.auth.blacklist-* 保持一致：
 * key = {keyPrefix}:{key}，field = tokenId。
 *
 * @author Typecoh
 */
@Data
@ConfigurationProperties(prefix = "typecoh.auth.blacklist")
public class BlacklistProperties {

    /** 环境前缀，如 sit / uat / prod */
    private String keyPrefix = "sit";

    /** 黑名单 key 后缀 */
    private String key = "token:blacklist";

    public String fullKey() {
        if (!StringUtils.hasText(keyPrefix)) {
            return key;
        }
        return keyPrefix.trim() + ":" + key;
    }
}
