package com.kiwoombank.web.config;

import com.togate.framework.core.code.CoreResponseCode;
import com.togate.framework.core.exception.ExceptionMapper;
import com.togate.framework.core.exception.TogateException;
import com.togate.framework.core.response.ApiResponses;
import com.togate.framework.core.web.WebResponsePolicy;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import tools.jackson.databind.ObjectMapper;

/**
 * Thymeleaf 화면용 계정·세션 설정입니다. API JWT 인증과 화면 세션 인증은 독립적입니다.
 * 화면 폼은 /login·/logout을 사용하고 API 세션 모드는 /api/login·/api/logout을 사용합니다.
 * 다중 서버에서는 공유 세션 저장소와 SessionRegistry 통합을 추가합니다.
 */
@Configuration(proxyBeanMethods = false)
public class ThymeleafSessionSecurity {
    @Bean ExceptionMapper securityExceptionMapper() {
        return error -> {
            if (error instanceof AccessDeniedException) return Optional.of(new TogateException(CoreResponseCode.FORBIDDEN));
            if (error instanceof AuthenticationException) return Optional.of(new TogateException(CoreResponseCode.UNAUTHORIZED));
            return Optional.empty();
        };
    }

    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean UserDetailsService userDetailsService(PasswordEncoder encoder,
            @Value("${togate.features.security.username}") String username,
            @Value("${togate.features.security.password}") String password) {
        if (username.isBlank() || password.length() < 12) {
            throw new IllegalArgumentException("TOGATE_SECURITY_USERNAME and TOGATE_SECURITY_PASSWORD (at least 12 characters) are required for Thymeleaf page sessions");
        }
        return new InMemoryUserDetailsManager(User.withUsername(username).password(encoder.encode(password)).roles("USER").build());
    }

    @Bean SessionRegistry sessionRegistry() { return new SessionRegistryImpl(); }
    @Bean HttpSessionEventPublisher httpSessionEventPublisher() { return new HttpSessionEventPublisher(); }

    @Bean
    @Order(2)
    SecurityFilterChain pageSecurityFilterChain(HttpSecurity http, ApiResponses responses, ObjectMapper mapper,
            WebResponsePolicy policy, SessionRegistry sessions) throws Exception {
        return configure(http, responses, mapper, policy, sessions, false);
    }

    static SecurityFilterChain configure(HttpSecurity http, ApiResponses responses, ObjectMapper mapper,
            WebResponsePolicy policy, SessionRegistry sessions, boolean api) throws Exception {
        http.cors(cors -> {});
        http.authorizeHttpRequests(authorize -> authorize
            .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
            .requestMatchers(HttpMethod.GET, "/api/security/csrf").permitAll()
            .requestMatchers(HttpMethod.GET, "/support", "/support/**").permitAll()
            .requestMatchers(HttpMethod.HEAD, "/support", "/support/**").permitAll()
            .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
            .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
            .requestMatchers("/api/**").hasRole("USER")
            .anyRequest().authenticated());

        var pageCache = new HttpSessionRequestCache();
        pageCache.setRequestMatcher(request -> "GET".equals(request.getMethod()) && policy.isHtmlRequest(request));
        http.requestCache(cache -> cache.requestCache(api ? new NullRequestCache() : pageCache));
        if (api) {
            http.formLogin(form -> form.loginProcessingUrl("/api/login")
                .successHandler((request, response, authentication) -> {
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    mapper.writeValue(response.getOutputStream(), responses.success(Map.of(
                        "username", authentication.getName(),
                        "roles", authentication.getAuthorities().stream().map(authority -> authority.getAuthority()).toList())));
                })
                .failureHandler((request, response, error) -> writeError(response, mapper, responses, CoreResponseCode.UNAUTHORIZED))
                .permitAll());
            http.logout(logout -> logout.logoutUrl("/api/logout").invalidateHttpSession(true).deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(HttpServletResponse.SC_NO_CONTENT)));
        } else {
            var success = new SavedRequestAwareAuthenticationSuccessHandler();
            success.setDefaultTargetUrl("/");
            http.formLogin(form -> form.loginProcessingUrl("/login").successHandler(success).failureUrl("/login?error").permitAll());
            http.logout(logout -> logout.logoutUrl("/logout").invalidateHttpSession(true).deleteCookies("JSESSIONID")
                .logoutSuccessUrl("/login?logout"));
        }
        http.sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            .sessionFixation(fixation -> fixation.changeSessionId())
            .maximumSessions(1).maxSessionsPreventsLogin(false).sessionRegistry(sessions)
            .expiredSessionStrategy(event -> {
                if (policy.isHtmlRequest(event.getRequest())) {
                    event.getResponse().sendRedirect(event.getRequest().getContextPath() + "/login?expired");
                } else {
                    writeError(event.getResponse(), mapper, responses, CoreResponseCode.UNAUTHORIZED);
                }
            }));
        http.csrf(csrf -> csrf.spa());
        var login = new LoginUrlAuthenticationEntryPoint("/login");
        http.exceptionHandling(errors -> errors
            .defaultAuthenticationEntryPointFor(login, policy::isHtmlRequest)
            .defaultAuthenticationEntryPointFor(
                (request, response, error) -> writeError(response, mapper, responses, CoreResponseCode.UNAUTHORIZED),
                request -> !policy.isHtmlRequest(request))
            .accessDeniedHandler((request, response, error) -> {
                if (policy.isHtmlRequest(request)) response.sendError(HttpServletResponse.SC_FORBIDDEN);
                else writeError(response, mapper, responses, CoreResponseCode.FORBIDDEN);
            }));
        http.headers(Customizer.withDefaults());
        return http.build();
    }

    private static void writeError(HttpServletResponse response, ObjectMapper mapper, ApiResponses responses, CoreResponseCode code) throws IOException {
        response.setStatus(code.status());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        mapper.writeValue(response.getOutputStream(), responses.failure(code));
    }
}
