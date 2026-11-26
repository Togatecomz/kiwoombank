package com.kiwoombank.web.config;

import java.util.List;
import java.net.URI;
import java.util.Arrays;
import com.togate.framework.core.code.ResponseCodeCatalog;
import com.kiwoombank.web.business.sample.code.SampleResponseCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.datetime.standard.DateTimeFormatterRegistrar;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

/**
 * 프로젝트별 MVC 확장과 응답 코드 등록 지점입니다. Boot의 MVC 자동 설정을 유지합니다.
 * 경로 변환·날짜 변환·인터셉터 등이 필요하면 WebMvcConfigurer 메서드를 필요한 범위로 추가합니다.
 * 예: addInterceptors에서 업무 인터셉터를 /api/orders/**에만 적용합니다.
 */
@Configuration(proxyBeanMethods = false)
public class WebMvcConfig implements WebMvcConfigurer {
    private final String[] allowedOrigins;
    private final boolean allowCredentials;

    public WebMvcConfig(@Value("${togate.web.cors.allowed-origins:}") String origins,
            @Value("${togate.web.cors.allow-credentials:false}") boolean allowCredentials) {
        this.allowedOrigins = origins.isBlank() ? new String[0] : Arrays.stream(origins.split(",", -1))
            .map(String::trim).map(WebMvcConfig::exactOrigin).distinct().toArray(String[]::new);
        this.allowCredentials = allowCredentials;
    }

    /** 분리 배포를 명시한 API만 허용합니다. 빈 기본값에서는 교차 출처 접근을 열지 않습니다. */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (allowedOrigins.length == 0) return;
        registry.addMapping("/api/**")
            .allowedOrigins(allowedOrigins)
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("Content-Type", "Authorization", "X-XSRF-TOKEN", "X-CSRF-TOKEN", "X-Request-Id")
            .exposedHeaders("X-Request-Id")
            .allowCredentials(allowCredentials);
    }

    private static String exactOrigin(String value) {
        try {
            URI origin = URI.create(value);
            if (!("http".equalsIgnoreCase(origin.getScheme()) || "https".equalsIgnoreCase(origin.getScheme()))
                    || origin.getHost() == null || origin.getRawUserInfo() != null
                    || (origin.getRawPath() != null && !origin.getRawPath().isEmpty())
                    || origin.getRawQuery() != null || origin.getRawFragment() != null
                    || origin.getPort() > 65535 || origin.getRawAuthority().endsWith(":") || value.contains("*")) {
                throw new IllegalArgumentException();
            }
            return value;
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("togate.web.cors.allowed-origins must contain exact http/https origins without paths or wildcards", invalid);
        }
    }

    /**
     * 업무 ENUM을 core에 등록합니다. 시작 시 중복 코드를 검사합니다.
     * 새 ENUM 예: 별도 Bean에서 () -> List.of(OrderResponseCode.values())를 반환합니다.
     * 여러 ENUM은 같은 카탈로그에 수집하거나 서로 다른 Bean 이름으로 등록할 수 있습니다.
     */
    @Bean
    public ResponseCodeCatalog sampleResponseCodeCatalog() {
        return () -> List.of(SampleResponseCode.values());
    }

    /**
     * MVC의 날짜/시간 문자열 변환에 ISO 형식을 사용합니다. JSON 직렬화 설정과는 별도입니다.
     * 확장 예: registry.addConverter(new OrderIdConverter());로 업무 식별자 변환기를 추가합니다.
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        DateTimeFormatterRegistrar registrar = new DateTimeFormatterRegistrar();
        registrar.setUseIsoFormat(true);
        registrar.registerFormatters(registry);
    }
}
