package com.example.activity.config;

import com.example.activity.util.AdminCheckInterceptor;
import com.example.activity.util.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;
    private final AdminCheckInterceptor adminCheckInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/auth/register");

        registry.addInterceptor(adminCheckInterceptor)
                .addPathPatterns(
                        "/api/activities",
                        "/api/activities/{id}",
                        "/api/activities/{id}/qr",
                        "/api/activities/{id}/offline",
                        "/api/activities/{id}/publish",
                        "/api/users",
                        "/api/users/{id}",
                        "/api/registrations",
                        "/api/registrations/{id}/approve",
                        "/api/registrations/{id}/reject",
                        "/api/registrations/export"
                );
    }
}
