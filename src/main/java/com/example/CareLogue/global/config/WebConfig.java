package com.example.CareLogue.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:8081",       // Metro 번들러 (웹 디버깅용)
                        "http://192.168.0.65:8081",    // Expo Metro IP
                        "http://192.168.0.65",         // 실제 기기 접속용 (포트 생략 대비)
                        "http://localhost:3000"        // 나중에 웹으로도 만들 거라면 추가
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}