package com.sheng.heritagenexus.common.config;

import com.sheng.heritagenexus.common.auth.JwtAuthHandlerInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private JwtAuthHandlerInterceptor jwtAuthHandlerInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthHandlerInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/",
                        "/auth/login",
                        "/auth/register",
                        "/files/**"
                );
    }
}
