package com.kiwoombank.web;

import com.kiwoombank.web.business.sample.service.SampleService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 외부 DB·브로커 없이 샘플 업무 로직을 검증하는 최소 단위 테스트입니다.
 * 설정/서버 통합 검증이 필요하면 별도 SpringBootTest를 추가하고 준비한 인프라만 연결합니다.
 */
class SampleApplicationTest {
    /**
     * 서비스 결과를 검사하는 기본 예제입니다. 업무 분기·경계값에 맞춰 검증을 확장합니다.
     * 확장 예: assertEquals("Hello Togate", new SampleService().greeting(null).get("message"));
     */
    @Test
    void sampleServiceReturnsItsBusinessResult() {
        assertEquals("Hello Togate", new SampleService().greeting("Togate").get("message"));
    }
}
