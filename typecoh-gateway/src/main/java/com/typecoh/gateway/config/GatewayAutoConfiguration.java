package com.typecoh.gateway.config;

import com.typecoh.common.redis.utils.StringRedisUtil;
import com.typecoh.gateway.auth.JwtTokenParser;
import com.typecoh.gateway.blacklist.TokenBlackLIstProvider;
import com.typecoh.gateway.filter.AuthenticationGlobalFilter;
import com.typecoh.gateway.filter.RateLimitGlobalFilter;
import com.typecoh.gateway.filter.UrlWhiteListGlobalFilter;
import com.typecoh.gateway.properties.GatewayAuthProperties;
import com.typecoh.gateway.properties.GatewayCorsProperties;
import com.typecoh.gateway.properties.GatewayRateLimitProperties;
import com.typecoh.gateway.properties.GatewayWhitelistProperties;
import com.typecoh.gateway.whitelist.RedisWhitelistProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.util.StreamUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 网关自动配置：装配白名单 Provider、JWT 解析器、黑名单校验器与 GlobalFilter 链。
 *
 * @author Typecoh
 */
@Configuration
@EnableConfigurationProperties({GatewayWhitelistProperties.class, GatewayAuthProperties.class,
        GatewayCorsProperties.class, GatewayRateLimitProperties.class})
public class GatewayAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "typecoh.gateway.whitelist", name = "enabled", havingValue = "true", matchIfMissing = true)
    public RedisWhitelistProvider redisWhitelistProvider(ReactiveStringRedisTemplate redisTemplate,
                                                         GatewayWhitelistProperties properties) {
        return new RedisWhitelistProvider(redisTemplate, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtTokenParser jwtTokenParser(GatewayAuthProperties properties) {
        return new JwtTokenParser(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public TokenBlackLIstProvider tokenBlackLIstProvider(GatewayAuthProperties properties, StringRedisUtil stringRedisUtil) {
        return new TokenBlackLIstProvider(properties.getBlacklistKeyPrefix(), properties.getBlacklistKey(), stringRedisUtil);
    }

    @Bean
    @ConditionalOnMissingBean(name = "urlWhiteListGlobalFilter")
    public GlobalFilter urlWhiteListGlobalFilter(RedisWhitelistProvider whitelistProvider) {
        return new UrlWhiteListGlobalFilter(whitelistProvider);
    }

    @Bean
    @ConditionalOnMissingBean(name = "authenticationGlobalFilter")
    public GlobalFilter authenticationGlobalFilter(GatewayAuthProperties properties,
                                                   JwtTokenParser jwtTokenParser,
                                                   TokenBlackLIstProvider tokenBlackLIstProvider) {
        return new AuthenticationGlobalFilter(properties, jwtTokenParser, tokenBlackLIstProvider);
    }

    @Bean
    @ConditionalOnMissingBean(name = "rateLimitGlobalFilter")
    public GlobalFilter rateLimitGlobalFilter(ReactiveStringRedisTemplate redisTemplate, GatewayRateLimitProperties properties) {
        DefaultRedisScript<List> script = new DefaultRedisScript<>();
        script.setScriptText(loadScript("lua/token_bucket.lua"));
        script.setResultType(List.class);
        return new RateLimitGlobalFilter(redisTemplate, script, properties);
    }

    private String loadScript(String location) {
        try (InputStream in = new ClassPathResource(location).getInputStream()) {
            return StreamUtils.copyToString(in, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("无法加载限流脚本: " + location, e);
        }
    }

    @Bean
    @ConditionalOnProperty(prefix = "typecoh.gateway.cors", name = "enabled", havingValue = "true", matchIfMissing = true)
    public CorsWebFilter corsWebFilter(GatewayCorsProperties properties) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(properties.getAllowedOriginPatterns());
        config.setAllowedMethods(properties.getAllowedMethods());
        config.setAllowedHeaders(properties.getAllowedHeaders());
        config.setExposedHeaders(properties.getExposedHeaders());
        config.setAllowCredentials(properties.isAllowCredentials());
        config.setMaxAge(properties.getMaxAge());
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}
