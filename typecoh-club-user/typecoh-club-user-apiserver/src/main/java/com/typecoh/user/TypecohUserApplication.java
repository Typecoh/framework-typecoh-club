package com.typecoh.user;

import org.checkerframework.checker.units.qual.C;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 用户服务启动类：注册 / 登录（JWT 签发）/ 个人信息管理
 *
 * @author Typecoh
 */
@SpringBootApplication
public class TypecohUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(TypecohUserApplication.class, args);
    }
}
