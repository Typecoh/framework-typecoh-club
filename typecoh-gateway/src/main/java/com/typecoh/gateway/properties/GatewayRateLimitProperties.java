package com.typecoh.gateway.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashSet;
import java.util.Set;

/**
 * 网关限流配置（Nacos 动态调参，支持总开关一键关闭）。
 *
 * @author Typecoh
 */
@Data
@ConfigurationProperties(prefix = "typecoh.gateway.rate-limit")
public class GatewayRateLimitProperties {

    /**
     * 总开关，false 时直接放行
     */
    private boolean enabled = true;

    /**
     * 限流维度：ip | user | api，默认 ip
     */
    private String dimension = "ip";

    /**
     * 每秒补充令牌数
     */
    private double replenishRate = 2;

    /**
     * 桶容量（瞬时突发上限）
     */
    private int burstCapacity = 5;

    /**
     * Redis key 前缀
     */
    private String keyPrefix = "typecoh:gateway:rl";

    /**
     * 豁免路径（精确匹配）
     */
    private Set<String> excludePaths = new HashSet<>();
}
