package com.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Spring Security 安全配置
 * 开放公开接口，保护需要认证的接口
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 公开接口：注册、登录、查看公开文章
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/articles", "/api/articles/", "/api/articles/*").permitAll()
                .requestMatchers("/api/articles?category=*").permitAll()
                // 其他接口需要认证（通过 Token 手动验证）
                .anyRequest().permitAll() // 认证逻辑在 Controller 层手动处理
            );

        return http.build();
    }
}
