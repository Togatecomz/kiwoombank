package com.kiwoombank.web.business.sample.code;

import com.togate.framework.core.code.ResponseCode;
import com.togate.framework.utils.json.JsonUtils;

/**
 * 프로젝트가 소유하는 업무 응답 코드 ENUM입니다. 외부 계약은 명시적 code 문자열을 사용합니다.
 * ENUM 이름·ordinal에 의존하지 않으며 코드는 core 코드 및 다른 업무 ENUM과 중복되지 않아야 합니다.
 * 항목 추가 예: ORDER_NOT_FOUND("ORDER-0404", "주문을 찾을 수 없습니다.", 404)
 * 여러 항목은 쉼표로 구분하고 마지막을 세미콜론으로 끝냅니다. 새 ENUM은 WebMvcConfig의 카탈로그에도 등록합니다.
 */
public enum SampleResponseCode implements ResponseCode {
    /**
     * 샘플 리소스가 없을 때 사용하는 업무 실패 코드입니다. HTTP 404와 SAMPLE-0404를 함께 반환합니다.
     */
    SAMPLE_NOT_FOUND("SAMPLE-0404", "The requested sample was not found.", 404);

    private final String code;
    private final String message;
    private final int status;

    /**
     * 응답 코드, 외부 공개 메시지, HTTP 상태를 한 곳에서 관리합니다. 내부 오류 상세나 개인정보는 메시지에 넣지 않습니다.
     */
    SampleResponseCode(String code, String message, int status) {
        this.code = code;
        this.message = message;
        this.status = status;

    }

    /**
     * 응답 JSON의 code에 기록하는 고유하고 안정적인 업무 식별자입니다.
     */
    public String code() { return code; }
    /**
     * 응답 JSON의 message에 기록하는 외부 공개용 메시지입니다.
     */
    public String message() { return message; }
    /**
     * 업무 실패를 반환할 때 사용할 HTTP 상태입니다. 예: 없음 404, 충돌 409, 잘못된 요청 400.
     */
    public int status() { return status; }
}
