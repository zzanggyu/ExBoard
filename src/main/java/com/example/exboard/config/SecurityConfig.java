package com.example.exboard.config;

import java.net.URI;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

@Configuration
public class SecurityConfig {

    @Bean
    // 공개 조회 경로와 로그인,로그아웃 후 이동 경로를 설정
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var requestCache = new HttpSessionRequestCache();
        var boardSuccess = new SimpleUrlAuthenticationSuccessHandler("/posts");
        var homeSuccess = new SimpleUrlAuthenticationSuccessHandler("/");

        return http
                .requestCache(cache -> cache.requestCache(requestCache))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/posts/new").authenticated()
                        .requestMatchers(HttpMethod.GET, "/", "/posts", "/posts/{idx}", "/css/**", "/js/session-timer.js", "/db-check", "/images/home.png")
                        .permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            // 로그인으로 넘어오기 전 글쓰기 요청이 있었으면 게시판 목록으로 이동
                            var savedRequest = requestCache.getRequest(request, response);
                            boolean fromWritePage = savedRequest != null
                                    && (request.getContextPath() + "/posts/new")
                                            .equals(URI.create(savedRequest.getRedirectUrl()).getPath());
                            requestCache.removeRequest(request, response);
                            var handler = fromWritePage ? boardSuccess : homeSuccess;
                            handler.onAuthenticationSuccess(request, response, authentication);
                        })
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/"))
                .build();
    }

    @Bean
    // 저장된 해시의 접두사에 따라 비밀번호 검증 방식을 선택
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
