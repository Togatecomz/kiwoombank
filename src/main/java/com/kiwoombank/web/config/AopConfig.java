package com.kiwoombank.web.config;

import java.util.concurrent.TimeUnit;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 선택 기능인 서비스 메서드 시간 측정 설정입니다. method-logging.enabled=true일 때 등록됩니다.
 * 실제 로그는 togate.method의 DEBUG 수준에서 기록하며 인자·반환값·본문은 기록하지 않습니다.
 * 환경별 로그 수준과 활성화 여부는 YAML에서 조정합니다.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "togate.features.method-logging", name = "enabled", havingValue = "true")
public class AopConfig {
    /**
     * 업무 메서드의 성공/실패와 실행 시간을 관찰하는 Aspect를 등록합니다.
     */
    @Bean
    public MethodTimingAspect methodTimingAspect() {
        return new MethodTimingAspect();
    }

    /**
     * 서비스 패키지의 public 메서드만 대상으로 하는 예제 Aspect입니다.
     * Spring 프록시를 거치는 호출에 적용되므로 같은 객체 내부 호출은 별도 설계를 고려합니다.
     */
    @Aspect
    public static class MethodTimingAspect {
        private static final Logger log = LoggerFactory.getLogger("togate.method");

        /**
         * 원래 결과와 예외를 그대로 유지하고 finally에서 소요 시간만 기록합니다.
         * 범위 변경 예: execution(public * com.company.orders..service..*.*(..))
         * 대상 범위를 넓힐 때 호출량과 중복 로그를 확인하고 개인정보·토큰·업무 인자를 로그에 추가하지 않습니다.
         */
        @Around("execution(public * com.kiwoombank.web.business..service..*.*(..))")
        public Object time(ProceedingJoinPoint invocation) throws Throwable {
            long started = System.nanoTime();
            String outcome = "success";
            try {
                return invocation.proceed();
            } catch (Throwable ex) {
                outcome = "error";
                throw ex;
            } finally {
                log.debug("method={} outcome={} durationMs={}", invocation.getSignature().toShortString(),
                    outcome, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started));
            }
        }
    }
}
