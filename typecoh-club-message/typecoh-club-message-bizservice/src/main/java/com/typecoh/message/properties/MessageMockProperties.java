package com.typecoh.message.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 消息发送模拟配置：用于本地/联调环境模拟第三方通道延迟与故障（验证调用方的熔断、重试、降级）。
 *
 * @author Typecoh
 */
@Data
@ConfigurationProperties(prefix = "message.mock")
public class MessageMockProperties {

    /** 是否启用模拟延迟/故障 */
    private boolean enabled = false;

    /** 模拟耗时（毫秒），如 5000 用于触发调用方超时 */
    private long delayMs = 0L;

    /** 是否模拟失败：抛出 RuntimeException，触发调用方 @Retry / @CircuitBreaker */
    private boolean fail = false;
}
