package com.kiwoombank.web.config;

import com.togate.framework.core.response.ApiResponses;
import com.togate.framework.core.web.WebResponsePolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;

/** 화면 로그인과 API 로그인은 같은 사용자·세션을 공유하며 각각 redirect와 JSON으로 응답합니다. */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    @Order(1)
    SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, ApiResponses responses, ObjectMapper mapper,
            WebResponsePolicy policy, SessionRegistry sessions) throws Exception {
        http.securityMatcher(policy::isApiPath);
        return ThymeleafSessionSecurity.configure(http, responses, mapper, policy, sessions, true);
    }
}
