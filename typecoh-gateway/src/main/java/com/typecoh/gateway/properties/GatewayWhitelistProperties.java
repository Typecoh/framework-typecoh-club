package com.typecoh.gateway.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关侧白名单 Redis 配置：定时从 Redis 拉取白名单路径并缓存到内存。
 *
 * @author Typecoh
 */
@Data
@ConfigurationProperties(prefix = "typecoh.gateway.whitelist")
public class GatewayWhitelistProperties {

    /**
     * 是否启用网关白名单过滤
     */
    private boolean enabled = true;

    /**
     * Redis key 前缀（需与业务服务侧 typecoh.whitelist.report.key-prefix 一致）
     */
    private String keyPrefix = "";

    /**
     * 拉取刷新周期（毫秒），默认 5000
     */
    private long refreshIntervalMs = 5000L;

    /**
     * 本地静态兜底路径（Redis 不可用时的最后防线），格式同 Redis 内条目：METHOD:path / *:path / path
     */
    private List<String> staticFallback = new ArrayList<>();
}
