package com.typecoh.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 网关启动类。
 *
 * @author Typecoh
 */
@SpringBootApplication
@EnableDiscoveryClient
public class TypecohGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(TypecohGatewayApplication.class, args);
    }
}
