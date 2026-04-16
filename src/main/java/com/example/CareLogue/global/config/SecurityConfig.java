package com.example.CareLogue.global.config;

import com.example.CareLogue.global.auth.jwt.JwtAuthFilter;
import com.example.CareLogue.global.auth.oauth2.CustomOAuth2UserService;
import com.example.CareLogue.global.auth.oauth2.OAuth2SuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor // final이 붙은 변수들을 자동으로 주입(연결)해주는 마법의 어노테이션
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2SuccessHandler oauth2SuccessHandler;
    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // JWT 사용하므로 세션은 무상태로!
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/loginSuccess", "/css/**").permitAll()
                        .anyRequest().authenticated()
                )
                // 1. OAuth2 로그인 설정
                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService)) // 내가 만든 서비스 등록
                        .successHandler(oauth2SuccessHandler) // 내가 만든 핸들러 등록
                );

        // 2. 문지기(JwtAuthFilter)를 시큐리티 필터 체인에 끼워넣기
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}