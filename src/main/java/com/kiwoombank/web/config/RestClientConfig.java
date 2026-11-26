package com.kiwoombank.web.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * JDK HTTP 클라이언트를 사용하는 동기 RestClient 설정입니다. 시작 시 외부 요청을 보내지 않습니다.
 * 기본 주소와 connect/read 제한은 application.yml 및 환경별 덮어쓰기로 조정합니다.
 */
@Configuration(proxyBeanMethods = false)
public class RestClientConfig {
    /**
     * partnerRestClient Bean을 등록합니다. 양수 연결/읽기 제한을 적용하고 자동 리다이렉트는 따르지 않습니다.
     * 서비스 사용 예: partnerRestClient.get().uri("/orders/{id}", id).retrieve().body(OrderDto.class);
     * 회사 인증 헤더·오류 변환이 필요하면 builder의 requestInterceptor/defaultStatusHandler를 업무 규약에 맞게 추가합니다.
     * 토큰·비밀번호를 상수로 넣거나 요청 전체를 로그에 기록하지 않습니다.
     */
    @Bean RestClient partnerRestClient(ObjectProvider<RestClient.Builder> builders,
            @Value("${togate.features.rest-client.base-url}") String baseUrl,
            @Value("${togate.features.rest-client.connect-timeout}") Duration connectTimeout,
            @Value("${togate.features.rest-client.read-timeout}") Duration readTimeout) {
        if (connectTimeout.isNegative() || connectTimeout.isZero() || readTimeout.isNegative() || readTimeout.isZero()) {
            throw new IllegalArgumentException("HTTP client timeouts must be positive");
        }
        HttpClient client = HttpClient.newBuilder().connectTimeout(connectTimeout).followRedirects(HttpClient.Redirect.NEVER).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(readTimeout);
        // 호스트가 제공한 Boot/사용자 builder의 converter·interceptor·관측 설정을 유지합니다.
        // 최소 MVC 배포본에 RestClient 자동 구성 모듈이 없을 때도 기존처럼 동작합니다.
        RestClient.Builder builder = builders.getIfAvailable(RestClient::builder);
        return builder.baseUrl(baseUrl).requestFactory(factory).build();
    }
}
