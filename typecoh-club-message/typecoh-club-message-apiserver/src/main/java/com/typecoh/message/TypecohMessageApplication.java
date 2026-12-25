package com.typecoh.message;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 消息服务启动类：短信、验证码、飞书消息等统一发送能力。
 *
 * @author Typecoh
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class TypecohMessageApplication {

    public static void main(String[] args) {
        SpringApplication.run(TypecohMessageApplication.class, args);
    }
}
