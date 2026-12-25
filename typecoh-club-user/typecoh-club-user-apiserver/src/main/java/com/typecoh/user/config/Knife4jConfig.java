package com.typecoh.user.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {
    @Bean
    public GroupedOpenApi admin() {
        return GroupedOpenApi.builder()
                .group("ADMIN")
                .pathsToMatch("/admin/**")
                .build();
    }

    /**
     * 配置用户API分组
     *
     * @return 用户API分组配置
     * @author pengqingyuan
     */
    @Bean
    public GroupedOpenApi api() {
        return GroupedOpenApi.builder()
                .group("API")
                .pathsToMatch("/api/**")
                .build();
    }

    /**
     * 配置用户Feign分组
     *
     * @return 用户Feign分组配置
     * @author pengqingyuan
     */
    @Bean
    public GroupedOpenApi feign() {
        return GroupedOpenApi.builder()
                .group("Feign")
                .pathsToMatch("/feign/**")
                .build();
    }
}
