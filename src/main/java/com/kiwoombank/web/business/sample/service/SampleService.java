package com.kiwoombank.web.business.sample.service;

import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 업무 로직을 배치하는 서비스 예제입니다. 트랜잭션·저장소·외부 통신은 이 계층에서 조합합니다.
 * 확장 예: 생성자에 OrderRepository 또는 TcpSocketClient를 주입해 업무 메서드에서 호출합니다.
 */
@Service
public class SampleService {
    /**
     * 이름을 이용해 샘플 업무 결과를 만듭니다. null 입력은 Togate로 처리합니다.
     * 실제 도메인에서는 Map 대신 전용 응답 DTO와 명확한 업무 예외를 사용할 수 있습니다.
     */
    public Map<String, String> greeting(String name) {
        return Map.of("message", "Hello " + (name == null ? "Togate" : name));
    }
}
