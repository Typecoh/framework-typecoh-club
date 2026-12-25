package com.typecoh.user.config;

import com.typecoh.message.feign.client.MessageClient;
import feign.RequestInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableFeignClients(clients = {MessageClient.class})
public class FeignConfig {

    @Bean
    public RequestInterceptor userRequestInterceptor() {
        return template -> template.header("X-Source", "framework-club-service");
    }
}