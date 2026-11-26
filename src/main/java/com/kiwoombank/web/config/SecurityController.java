package com.kiwoombank.web.config;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.DeferredCsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 로그인 전과 로그인·로그아웃 뒤에 GET /api/security/csrf로 새 토큰을 조회합니다.
 * 반환한 headerName/token 또는 XSRF-TOKEN 쿠키를 사용해 변경 요청의 X-XSRF-TOKEN 헤더를 설정합니다.
 * 세션 인증 요청은 JSESSIONID 쿠키도 함께 보내야 합니다. 로그인 POST도 CSRF 보호를 적용합니다.
 */
@RestController
public class SecurityController {
    @GetMapping("/api/security/csrf")
    public ResponseEntity<Map<String, String>> csrf(HttpServletRequest request) {
        // request의 CsrfToken은 화면용 XOR 토큰입니다. SPA 헤더에는 필터가 보관한 원본 토큰을 사용합니다.
        var token = ((DeferredCsrfToken) request.getAttribute(DeferredCsrfToken.class.getName())).get();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(Map.of("headerName", token.getHeaderName(), "token", token.getToken()));
    }
}
