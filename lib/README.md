# Togate SDK

SDK: 0.1.0-rc.2 (현재 제공되는 출시 후보 버전).
실행 JAR는 togate-modules-be-0.1.0-rc.2.jar 한 개만 Gradle에 명시합니다. sources JAR와 POM은 개발 참고용입니다.
SDK의 외부 라이브러리는 build.gradle에 원본 POM·제외 규칙을 반영하며 준비 캐시에서 --offline으로 해석합니다.
SDK 버전을 교체하면 JAR만 바꾸지 말고 생성 템플릿·POM·의존성 캐시·CVE 조회·통합 검증도 갱신합니다.
