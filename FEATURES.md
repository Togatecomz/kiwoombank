## 선택 기능 설정

- **togate-sdk**: SDK JAR·기본 BE 기능·회사 Provider·설정 생성
- **togate-utils**: JSON·자료형 변환·포맷팅·마스킹·정제·페이징·CSV/Excel
- **validation**: 요청 DTO 검증과 Hibernate Validator
- **aop**: 서비스 이름·상태·소요 시간 기록
- **security**: 세션 폼 로그인·역할 권한·API JSON 401/403
- **mybatis**: Mapper 스캔·XML 위치·최소 조회 Mapper
- **oracle-ojdbc8**: JDK 21 인증 19c 계열 ojdbc8 드라이버; Boot BOM 버전 상향 차단; 별도 Oracle DB 필요
- **rest-client**: JDK HTTP 클라이언트·기본 주소·연결/응답 제한시간 설정

세션 기반 폼 로그인에는 TOGATE_SECURITY_USERNAME과 12자 이상의 TOGATE_SECURITY_PASSWORD가 필요합니다. 기본 계정은 없으며 초기 메모리 계정은 USER 역할입니다. /api/admin/**와 /admin/**는 ADMIN 역할을 요구합니다. GET /login은 기본 로그인 화면이며 POST /api/login은 username/password 폼 파라미터를 받습니다(JSON 요청 본문 아님). API 로그인 성공은 공통 JSON 200, 실패는 공통 JSON 401입니다. POST /api/logout 성공은 204이며 세션과 쿠키를 삭제합니다. GET /api/security/csrf는 로그인 전에도 접근할 수 있으며 headerName/token JSON과 XSRF-TOKEN 쿠키를 제공합니다. 변경 요청과 로그인/로그아웃에는 반환한 토큰을 X-XSRF-TOKEN 헤더에 넣고 세션 쿠키를 함께 보냅니다. 로그인/로그아웃 후 CSRF 토큰을 다시 조회합니다. /api/**·/actuator/**·/ws/**는 인증 실패 시 JSON 401/403을 유지하며 나머지 HTML 화면 요청은 /login으로 이동합니다. 사용자당 동시 세션은 1개이고 새 로그인 시 기존 세션은 다음 요청에서 만료됩니다. 초기 계정 공유와 다중 서버의 세션 저장소/레지스트리 정책을 확인합니다.

Thymeleaf 화면은 별도의 세션 보안 체인을 사용합니다. POST /login은 username/password와 CSRF 폼 토큰을 받아 저장된 화면 요청 또는 /로 이동하며 POST /logout은 /login?logout으로 이동합니다. 화면 권한 부족은 HTML 403이고 만료된 세션은 /login?expired로 이동합니다. 세션 체인은 동일한 SessionRegistry를 사용합니다. 화면용 TOGATE_SECURITY_USERNAME과 12자 이상의 TOGATE_SECURITY_PASSWORD가 필요합니다.

API 세션 체인의 POST /api/login·/api/logout·GET /api/security/csrf 계약은 React와 같습니다. 화면 로그인으로 만든 세션도 API에서 사용할 수 있지만 API 응답은 JSON을 유지합니다.

DB 접근 방식은 하나만 선택합니다. 드라이버가 없으면 H2를 자동 포함하며 H2의 local 모드는 메모리 DB를 사용합니다. PostgreSQL/MySQL/Oracle의 local 모드는 사용 가능한 DB와 DB_USERNAME·DB_PASSWORD가 필요하고 DB_URL로 localhost 예시를 덮어쓸 수 있습니다. 모든 dev/prod DB 구성에는 DB_URL·DB_USERNAME·DB_PASSWORD가 필요합니다. 운영 스키마 자동 변경은 활성화하지 않습니다.

partnerRestClient Bean은 PARTNER_BASE_URL(기본 http://localhost:9090), 연결 제한 3초, 응답 제한 10초를 사용합니다. 시작 시 외부 요청을 보내지 않습니다.

Oracle은 JDK 21 인증 19c 계열의 Thin ojdbc8 드라이버 19.33.0.0을 사용하며 네이티브 Oracle Client는 필요하지 않습니다. 엄격한 의존성 제약으로 Boot BOM이 JDK 21 인증 대상이 아닌 23.x ojdbc8 계열로 바꾸는 것을 막습니다. 서비스 이름 기반 JDBC URL과 DB 자격증명을 공급합니다. Oracle Database와 선택 구성인 Wallet/UCP는 포함하지 않습니다. MyBatis 샘플 조회는 select 1 from dual을 사용합니다.

Togate Utils는 JSON/DTO/Map 변환, 엄격한 단일 값 변환, 포맷팅/역파싱, 마스킹, 명시적으로 선택한 파라미터/HTML 정제, 페이징과 CSV/XLSX 코덱을 제공합니다. docs/TOGATE_UTILS.md와 business/utils/UtilsExamples.java를 확인합니다. JSON 변환은 Bean Validation을 실행하지 않습니다. XLSX는 사용자 값을 텍스트 셀로 기록합니다. CSV readExport는 이 코덱이 내보낸 후 변경하지 않은 결과만 복원하며 read는 외부 CSV의 셀 문자열을 보존합니다. DB 페이징은 업무 SQL 또는 JPA 어댑터에서 명시적으로 구현합니다.
