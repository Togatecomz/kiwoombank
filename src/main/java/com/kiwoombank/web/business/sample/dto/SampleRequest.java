package com.kiwoombank.web.business.sample.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Validation 선택 시 생성되는 요청 DTO입니다. name의 null·빈 문자열·공백 문자열을 거부합니다.
 * 다른 필드의 제약 조건과 사용자 메시지는 업무 규칙에 맞춰 추가합니다.
 * 확장 예: record OrderRequest(@NotBlank String orderId, @Min(1) int quantity) {}
 * 예제의 추가 제약 조건을 실제 사용할 때는 해당 jakarta.validation import를 함께 작성합니다.
 */
public record SampleRequest(@NotBlank(message = "Name is required.") String name) {}
