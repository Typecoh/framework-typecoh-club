package com.typecoh.gateway.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 网关认证配置：JWT 验签公钥 + 黑名单 Redis 键 + 透传请求头名映射。
 *
 * @author Typecoh
 */
@Data
@ConfigurationProperties(prefix = "typecoh.gateway.auth")
public class GatewayAuthProperties {

    /**
     * JWT 验签公钥（PEM base64 / RS256），与用户服务签发密钥同一对。
     */
    private String publicKey;

    /**
     * 从请求头读取 Token 的 Header 名（默认 Authorization）
     */
    private String tokenHeader = "Authorization";

    /**
     * Token 前缀，为空表示直接取 Header 值；常见 "Bearer "
     */
    private String tokenPrefix = "Bearer ";

    /**
     * Token 黑名单 Hash key 后缀，实际 key = {keyPrefix}:{blacklistKey}
     */
    private String blacklistKey = "token:blacklist";

    /**
     * Token 黑名单读取的 key 前缀（需与用户服务写入时一致）
     */
    private String blacklistKeyPrefix = "";
}
