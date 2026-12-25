package com.typecoh.user.config;

import com.typecoh.user.infrastructure.properties.BlacklistProperties;
import com.typecoh.user.infrastructure.properties.JwtProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT 签发 / 黑名单配置装配
 *
 * @author Typecoh
 */
@Configuration
@EnableConfigurationProperties({JwtProperties.class, BlacklistProperties.class})
public class JwtConfig {
}
