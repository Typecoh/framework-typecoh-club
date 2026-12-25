package com.typecoh.user.config;

import com.typecoh.common.web.intercepter.AdminContextInterceptor;
import com.typecoh.common.web.intercepter.UserContextInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvc 装配：注册 common 的 UserContextInterceptor，把网关透传 Header 还原为 UserContext
 *
 * @author Typecoh
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final UserContextInterceptor userContextInterceptor;
    private final AdminContextInterceptor adminContextInterceptor;

    public WebMvcConfig(UserContextInterceptor userContextInterceptor, AdminContextInterceptor adminContextInterceptor) {
        this.userContextInterceptor = userContextInterceptor;
        this.adminContextInterceptor = adminContextInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userContextInterceptor).addPathPatterns("/api/**");
        registry.addInterceptor(adminContextInterceptor).addPathPatterns("/admin/**");
    }
}
