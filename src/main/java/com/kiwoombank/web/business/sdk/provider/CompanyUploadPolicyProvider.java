package com.kiwoombank.web.business.sdk.provider;

import com.togate.modules.upload.domain.UploadContext;
import com.togate.modules.upload.domain.UploadFeaturePolicy;
import com.togate.modules.upload.service.UploadPolicyProvider;

/**
 * 사용자·업무 기능·엔티티 관계에 맞는 업로드 정책의 확장 지점입니다.
 * 기본은 모두 거부입니다. upload.enabled=true만 바꿔도 임의 파일이 허용되지 않습니다.
 * 실행 파일 허용·악성코드 검사 생략 등을 기본 예제로 제공하지 않습니다.
 */
public class CompanyUploadPolicyProvider implements UploadPolicyProvider {
    /**
     * context는 SDK/회사 서버가 만든 값입니다. 클라이언트 JSON의 featureId·사용자·기존 파일 개수를 그대로 신뢰하지 않습니다.
     * 실제 업무 인가를 구현한 뒤 아래 형태로 허용 정책을 반환합니다(주석이므로 현재는 실행되지 않습니다).
     *   // if (context.principal() != null && accountService.canAttach(context.principal(), context.entityId())
     *   //         && "upload.file".equals(context.featureId())) {
     *   //     return UploadFeaturePolicy.builder().allowedExtensions("pdf", "txt")
     *   //         .maxFileSizeBytes(5L * 1024 * 1024).maxFilesPerRequest(1)
     *   //         .maxTotalFileBytesPerRequest(5L * 1024 * 1024).maxFilesPerEntity(3).build();
     *   // }
     * SDK 자체 확장자·파일 형식·서블릿 상한도 함께 충족해야 합니다. 업무 DB의 확정/교체 트랜잭션은 호스트가 처리합니다.
     */
    @Override public UploadFeaturePolicy policyFor(UploadContext context) {
        return UploadFeaturePolicy.deny();
    }
}
