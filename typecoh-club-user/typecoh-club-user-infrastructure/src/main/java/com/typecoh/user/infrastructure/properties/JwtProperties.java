package com.typecoh.user.infrastructure.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 签发配置：JKS 密钥库内含 RSA 私钥，与网关 application.yml 中的公钥是同一对密钥。
 *
 * @author Typecoh
 */
@Data
@ConfigurationProperties(prefix = "typecoh.auth.jwt")
public class JwtProperties {

    /** JKS 密钥库路径 */
    private String keystorePath;

    /** JKS 密钥库密码 */
    private String keystorePassword;

    /** 私钥别名 */
    private String keystoreAlias;

    /** 签发者 */
    private String issuer = "typecoh";
}
