package com.kiwoombank.web.business.sdk.provider;

import com.togate.modules.validation.domain.ModuleValidationError;
import com.togate.modules.validation.domain.ModuleValidationRequest;
import com.togate.modules.validation.service.ModuleValidator;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * UI 종류와 무관한 서버 업무 검증 예제입니다. 이름 필수·100자 제한을 검사하며 저장은 수행하지 않습니다.
 * 업무/테넌트 접근 인가는 회사 사용자 서비스로 먼저 확인하고, 저장 트랜잭션에서도 필요한 규칙을 다시 검증합니다.
 */
public class CompanyValidationProvider implements ModuleValidator {
    /** POST /api/modules/validation/company_sample의 고유 검증기 ID입니다. 다른 ModuleValidator와 중복시키지 않습니다. */
    @Override public String id() { return "company_sample"; }

    /**
     * SDK가 크기·중첩·JSON 값과 인증 이름을 검사한 뒤 호출합니다. 직접 호출해도 미인증은 거부합니다.
     * request.context()의 사용자·권한 정보는 신뢰하지 않습니다. 예: accountService.requireTenant(principal.getName()).
     * 오류 목록은 HTTP 200의 valid=false 결과이며, 접근 거부 같은 HTTP 오류와 구분합니다.
     * 규칙 확장 예: 외부 필드 키를 고정해서 검사하고 원문 데이터·토큰·DB 값을 오류 메시지에 복사하지 않습니다.
     */
    @Override public List<ModuleValidationError> validate(ModuleValidationRequest request, Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        Object value = request.data().get("name");
        if (!(value instanceof String name) || name.isBlank()) {
            return List.of(new ModuleValidationError(null, "name", "REQUIRED", "이름을 입력하세요."));
        }
        if (name.length() > 100) {
            return List.of(new ModuleValidationError(null, "name", "MAX_LENGTH", "이름은 100자 이내로 입력하세요."));
        }
        return List.of();
    }
}
