package com.typecoh.gateway.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * 网关 CORS 配置：集中处理跨域，下游服务无需重复配置。
 *
 * @author Typecoh
 */
@Data
@ConfigurationProperties(prefix = "typecoh.gateway.cors")
public class GatewayCorsProperties {

    private boolean enabled = true;

    /**
     * 允许的来源，支持通配符（如 *），allow-credentials=true 时也必须用 patterns 而非 origins
     */
    private List<String> allowedOriginPatterns = List.of("*");

    private List<String> allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD");

    private List<String> allowedHeaders = List.of("*");

    private List<String> exposedHeaders = List.of();

    private boolean allowCredentials = false;

    /**
     * 预检结果缓存秒数
     */
    private long maxAge = 1800L;
}
