package com.kiwoombank.web.config;

import com.kiwoombank.web.business.sdk.provider.CompanyGridDataProvider;
import com.kiwoombank.web.business.sdk.provider.CompanyUploadPolicyProvider;
import com.kiwoombank.web.business.sdk.provider.CompanyValidationProvider;
import com.togate.modules.common.controller.ModuleExceptionHandler;
import com.togate.modules.common.domain.ModuleError;
import com.togate.modules.upload.service.UploadPolicyProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * 선택한 Togate SDK에 회사 구현을 연결합니다. 기본 SDK 서비스·컨트롤러는 JAR의 자동 설정이 등록합니다.
 * com.togate.modules를 별도로 ComponentScan하면 중복 빈이 생길 수 있으므로 추가하지 않습니다.
 * Grid·검증 Provider의 예제 등록은 togate.sdk.providers.*.enabled=false로 끌 수 있습니다.
 * 회사 구현을 추가할 때 데이터셋/검증기 ID는 고유하게 하고 업로드 정책은 한 개만 등록합니다.
 * 프로젝트의 AutoConfiguration.imports에서 로드하여 모든 사용자 설정 뒤, SDK 기본 자동 설정 앞에 적용합니다.
 * 따라서 사용자 Bean이 먼저 등록되고 기본 회사 예제의 ConditionalOnMissingBean이 등록 순서에 의존하지 않습니다.
 */
@AutoConfiguration(beforeName = "com.togate.modules.config.TogateModulesAutoConfiguration")
@ConditionalOnProperty(prefix = "togate.modules", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TogateSdkConfig {
    /**
     * company_sample 데이터셋의 최소 공급자입니다. 처음에는 실제 DB 조회 없이 빈 페이지를 반환합니다.
     * 실제 조회 시 Provider에서 사용자·테넌트 조건을 확인하고 SQL 바인딩/허용 필드 매핑을 구현합니다.
     */
    @Bean
    @ConditionalOnProperty(prefix = "togate.sdk.providers.grid", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean(CompanyGridDataProvider.class)
    CompanyGridDataProvider companyGridDataProvider() { return new CompanyGridDataProvider(); }

    /**
     * company_sample 검증기에 이름 필수/100자 제한을 제공합니다. 실제 업무 저장·트랜잭션은 구현하지 않습니다.
     * 예: togate.sdk.providers.validation.enabled=false로 예제 등록을 끄고 회사 ModuleValidator를 등록합니다.
     */
    @Bean
    @ConditionalOnProperty(prefix = "togate.sdk.providers.validation", name = "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean(CompanyValidationProvider.class)
    CompanyValidationProvider companyValidationProvider() { return new CompanyValidationProvider(); }

    /**
     * 업로드를 활성화하더라도 회사 정책을 구현하기 전에는 모든 새 파일을 거부합니다.
     * 다른 UploadPolicyProvider 빈을 등록하면 이 기본 회사 예제 대신 그 빈을 사용합니다.
     * SDK의 Servlet 전역 한도·확장자 한도는 업무 정책을 느슨하게 바꿔도 계속 상한으로 적용됩니다.
     */
    @Bean
    @ConditionalOnMissingBean(UploadPolicyProvider.class)
    CompanyUploadPolicyProvider companyUploadPolicyProvider() { return new CompanyUploadPolicyProvider(); }

    /**
     * SDK 원래 오류 응답(code/message)을 유지하는 전용 Advice입니다. concrete 반환형으로 우선순위가 명확히 검색됩니다.
     * 기본 SDK Advice는 ConditionalOnMissingBean으로 물러나므로 두 개가 동시에 등록되지 않습니다.
     * 회사 SDK Advice를 직접 등록할 때에도 SDK 범위와 core보다 높은 우선순위를 유지합니다.
     */
    @Bean
    @ConditionalOnMissingBean(ModuleExceptionHandler.class)
    TogateSdkAdviceFactory.SdkModuleExceptionHandler sdkModuleExceptionHandler() {
        return new TogateSdkAdviceFactory().new SdkModuleExceptionHandler();
    }
}

/**
 * Advice 인스턴스 생성만 담당하는 일반 클래스입니다. Configuration/Component로 등록하지 않습니다.
 * Configuration 클래스의 내부 Advice는 비정적이어도 설정 파서가 자동 등록할 수 있어 여기에 분리합니다.
 */
final class TogateSdkAdviceFactory {
    /**
     * SDK 컨트롤러에만 적용합니다. 업무 컨트롤러의 core 공통 JSON 구조는 바꾸지 않습니다.
     * inherited SDK 입력/업로드 오류 처리와 native DTO를 재사용하며 성공 응답을 별도 envelope로 감싸지 않습니다.
     * 일반 클래스의 비정적 내부 클래스로 두어 ComponentScan·설정 파서의 자동 후보가 되지 않게 합니다.
     * TogateSdkConfig의 조건부 Bean 팩토리가 등록·교체를 한 곳에서 관리합니다.
     */
    @RestControllerAdvice(basePackages = "com.togate.modules")
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public final class SdkModuleExceptionHandler extends ModuleExceptionHandler {
        /**
         * SDK의 인증·미등록 데이터셋·접근 거부 상태를 보존합니다. 이 처리가 없으면 core의 일반 Exception 처리가 500으로 바꿀 수 있습니다.
         * exception reason/원문·서버 경로는 응답에 복사하지 않고 고정된 공개 메시지를 사용합니다.
         */
        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ModuleError> status(ResponseStatusException error) {
            int status = error.getStatusCode().value();
            String code = switch (status) {
                case 400 -> "INVALID_REQUEST";
                case 401 -> "UNAUTHORIZED";
                case 403 -> "FORBIDDEN";
                case 404 -> "NOT_FOUND";
                case 409 -> "CONFLICT";
                case 413 -> "PAYLOAD_TOO_LARGE";
                case 415 -> "UNSUPPORTED_MEDIA_TYPE";
                default -> status >= 500 ? "INTERNAL_ERROR" : "REQUEST_REJECTED";
            };
            String message = switch (status) {
                case 401 -> "인증된 사용자 정보가 필요합니다.";
                case 403 -> "해당 기능에 접근할 권한이 없습니다.";
                case 404 -> "요청한 기능 또는 데이터를 찾을 수 없습니다.";
                default -> status >= 500 ? "요청을 처리할 수 없습니다." : "요청 조건과 권한을 확인하세요.";
            };
            return ResponseEntity.status(error.getStatusCode()).body(new ModuleError(code, message));
        }
    }
}
