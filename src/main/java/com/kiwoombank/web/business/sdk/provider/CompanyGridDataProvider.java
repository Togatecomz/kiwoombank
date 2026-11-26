package com.kiwoombank.web.business.sdk.provider;

import com.togate.modules.data.domain.PageQuery;
import com.togate.modules.data.domain.PageResult;
import com.togate.modules.data.service.GridDataProvider;
import java.security.Principal;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * 회사 DB를 SDK 원격 Grid에 연결하는 최소 구현입니다. 기본값은 인증된 사용자에게 빈 결과를 반환합니다.
 * 실제 데이터가 있는 것처럼 임의 행을 만들지 않으며, 업무 DB·테이블·SQL·트랜잭션은 프로젝트에서 구현합니다.
 * 예: 생성자에 회사 Repository를 주입하고 query에서 principal의 권한/테넌트를 서버 기준으로 확인합니다.
 */
public class CompanyGridDataProvider implements GridDataProvider {
    /**
     * POST /api/modules/data/company_sample/query에 사용할 고유 ID입니다.
     * 예: dataset을 orders로 바꾸면 URL도 /data/orders/query가 됩니다. 다른 Provider와 중복시키지 않습니다.
     */
    @Override public String dataset() { return "company_sample"; }

    /**
     * 외부에 공개하고 정렬·필터에 사용할 필드 이름입니다. SQL 컬럼/표현식을 사용자 입력에서 직접 만들지 않습니다.
     * 예: Set.of("id", "name", "createdAt")로 확장하고 각 필드를 고정 SQL 식별자에 매핑합니다.
     */
    @Override public Set<String> fields() { return Set.of("id", "name"); }

    /**
     * 검증된 페이지 조건을 받지만 행/테넌트 인가는 이 구현의 책임입니다.
     * 기본 구현은 인증 이름만 확인하고 빈 페이지(last_page=1,last_row=0)를 반환합니다.
     * 실제 구현 예:
     *   // var actor = accountService.requireAuthorizedActor(principal.getName());
     *   // return repository.findPage(actor.tenantId(), query); // 값은 바인딩하고 sort/filter 필드는 허용 목록으로 매핑
     * data에는 fields()에 포함한 키만 반환하고 행 수는 query.size() 이하여야 합니다.
     */
    @Override public PageResult query(PageQuery query, Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return new PageResult(1, 0, List.of());
    }
}
