package com.kiwoombank.web.business.sample.controller;

import java.util.Map;
import com.togate.framework.core.response.ApiResponse;
import com.togate.framework.core.response.ApiResponses;
import com.togate.framework.core.exception.TogateException;
import com.kiwoombank.web.business.sample.code.SampleResponseCode;
import com.kiwoombank.web.business.sample.dto.SampleRequest;
import com.kiwoombank.web.business.sample.service.SampleService;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

/**
 * 공통 JSON 응답·업무 예외·환경 선택을 보여주는 MVC 컨트롤러 예제입니다.
 * 업무 도메인별 Controller/Service/DTO/응답 ENUM으로 교체하거나 같은 구조로 확장합니다.
 * URL 예: 별도 주문 컨트롤러에 RequestMapping("/api/orders")와 조회/생성 메서드를 추가합니다.
 * Security 선택 시 아래 경로의 인증·역할 및 변경 요청의 CSRF 정책도 함께 적용됩니다.
 */
@RestController
@RequestMapping("/api/sample")
public class SampleController {
    private final ApiResponses responses;
    private final SampleService service;
    private final Environment environment;

    /**
     * 공통 응답 생성기, 업무 서비스, 환경값을 생성자로 주입합니다.
     * 업무 저장소는 컨트롤러에서 직접 호출하기보다 서비스의 의존성으로 연결합니다.
     */
    public SampleController(ApiResponses responses, SampleService service, Environment environment) {
        this.responses = responses;
        this.service = service;
        this.environment = environment;
    }

    /**
     * GET /api/sample: 성공 응답과 현재 모드를 반환하는 확인용 API입니다.
     * 업무 조회 예: responses.success(orderService.find(id))처럼 DTO를 data에 담습니다.
     */
    @GetMapping
    public ApiResponse<Map<String, String>> sample() {
        return responses.success(Map.of("message", "Hello Togate", "mode", environment.getProperty("togate.mode", "local")));
    }

    /**
     * POST /api/sample: 요청 DTO를 서비스에 전달하고 공통 성공 구조로 반환합니다.
     * Validation 선택 시 생성기가 요청에 Valid를 붙입니다. DTO 제약 조건은 업무 규칙에 맞춰 추가합니다.
     * 요청 예: {"name":"Togate"}. 민감한 요청 본문을 로그에 직접 추가하지 않습니다.
     */
    @PostMapping
    public ApiResponse<Map<String, String>> create(@Valid @RequestBody SampleRequest request) {
        return responses.success(service.greeting(request.name()));
    }

    /**
     * 업무 예외 예제입니다. ENUM의 HTTP 상태·코드·메시지를 공통 예외 처리기가 사용합니다.
     * 확장 예: throw new TogateException(OrderResponseCode.ORDER_NOT_FOUND);
     */
    @GetMapping("/error")
    public ApiResponse<Void> businessError() {
        throw new TogateException(SampleResponseCode.SAMPLE_NOT_FOUND);
    }

    /**
     * 예상하지 못한 오류의 공통 500 응답과 내부 메시지 정제를 확인하는 예제입니다.
     * 실제 업무에서는 정상 흐름으로 사용하지 말고 이 확인용 API의 공개 필요성을 결정합니다.
     */
    @GetMapping("/failure")
    public ApiResponse<Void> internalError() {
        throw new IllegalStateException("INTERNAL_SENTINEL_MUST_NOT_BE_EXPOSED");
    }
}
