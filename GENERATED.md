# Togate 생성 프로젝트

Generator와 Features는 검증 도구가 생성기 버전과 선택 기능을 추적하는 고정 메타데이터 키입니다.

- Generator: 0.7.1
- 프로젝트 유형: Spring Boot MVC
- 프로젝트 유형 ID: spring-boot-mvc
- Java 대상 버전: 21
- Spring Boot: 4.1.3
- Gradle: 9.9.2
- Frontend: thymeleaf
- Features: aop, mybatis, oracle-ojdbc8, rest-client, security, togate-sdk, togate-utils, validation

이 프로젝트에 Gradle 배포본·core JAR·준비된 의존성 캐시를 복사했습니다.
의존성 해석에 외부 저장소 접속은 필요하지 않습니다. build.cmd/build.sh를 사용하며 직접 Gradle을 호출할 때도 --offline이 필요합니다.
공통 설정은 application.yml, 환경 정책과 접속 설정은 application_local/dev/prod.yml에서 관리합니다.
선택한 기능에 따라 로컬/내부 인프라나 환경변수가 필요할 수 있으므로 실행 전에 FEATURES.md를 확인합니다.
최종 프로젝트 게시 전에 실행·테스트·빌드 플러그인 의존성을 승인 목록과 대조해 오프라인으로 해석했습니다.
gradle.lockfile, buildscript-gradle.lockfile, gradle/dependency-inventory.json, .togate-project.properties를 소스와 함께 커밋합니다.
기존 생성 파일은 갱신 전에 검토해야 하며 생성기는 이미 존재하는 디렉터리를 덮어쓰지 않습니다.
- 형상 관리: git
