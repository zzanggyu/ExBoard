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
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

@Configuration
public class SecurityConfig {

    @Bean
    // 공개 조회 경로와 로그인,로그아웃 후 이동 경로를 설정
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var requestCache = new HttpSessionRequestCache();
        var replySuccess = new SavedRequestAwareAuthenticationSuccessHandler();
        replySuccess.setRequestCache(requestCache);
        var boardSuccess = new SimpleUrlAuthenticationSuccessHandler("/posts");
        var homeSuccess = new SimpleUrlAuthenticationSuccessHandler("/");

        return http
                .requestCache(cache -> cache.requestCache(requestCache))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/posts/new", "/posts/{idx}/replies/new").authenticated()
                        .requestMatchers(HttpMethod.GET, "/", "/posts", "/posts/{idx}", "/css/**", "/js/session-timer.js", "/js/replies.js", "/db-check", "/images/home.png")
                        .permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            // 댓글에서 시작한 로그인은 원래 요청으로 복귀
                            var savedRequest = requestCache.getRequest(request, response);
                            String savedPath = savedRequest == null ? "" : URI.create(savedRequest.getRedirectUrl()).getPath();
                            String contextPath = request.getContextPath();
                            if (savedPath.startsWith(contextPath)
                                    && savedPath.substring(contextPath.length()).matches("/posts/[0-9]+/replies/new")) {
                                replySuccess.onAuthenticationSuccess(request, response, authentication);
                                return;
                            }
                            boolean fromWritePage = (contextPath + "/posts/new").equals(savedPath);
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
