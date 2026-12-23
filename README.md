# kiwoombank

Togate Starter가 생성한 Spring Boot MVC / JDK 21 프로젝트입니다. core는 항상 포함됩니다. BE SDK와 Utils는 각각 선택 기능이며 프런트엔드 패키지는 별도로 제공합니다.

선택한 FE 구조는 **Thymeleaf 서버 렌더링** (`thymeleaf`)입니다. React 선택은 REST API 백엔드를 생성하며 Node/npm이나 React 앱을 자동 설치하지 않습니다. Thymeleaf 선택은 `/sample` 화면·폼과 오류 뷰를 추가하고 기존 `/api/sample` REST API도 함께 제공합니다.

화면의 `@Controller`는 뷰·모델·리다이렉트를 사용하고 `@RestController`, `@ResponseBody` 및 JSON `ResponseEntity`는 API 계약을 유지합니다. 업무 API의 공통 응답은 `ApiResponses`로 명시적으로 만들며 SDK·CSRF 조회·Actuator·파일 다운로드는 각자의 원래 형식을 유지합니다. Thymeleaf 폼은 Validation 선택 시 필드 오류를 화면에 표시합니다.

FE는 `.togate-project.properties`에 기록되어 유지보수와 업그레이드 후보 생성에도 적용됩니다. 기존 manifest에 FE가 없으면 이전 REST 구조인 `react`로 해석합니다.

선택한 기능과 필요한 환경변수·외부 인프라는 [FEATURES.md](FEATURES.md)를 확인합니다.

선택한 SDK 라이브러리는 `lib/`, core와 선택한 Utils 라이브러리는 `libs/`에 복사합니다. 소스 JAR는 IDE 참고용이며 실행 클래스 경로에는 추가하지 않습니다. 라이브러리와 같은 릴리스의 생성 설정·의존성 잠금·준비 캐시를 함께 유지합니다.

## Windows에서 클론 후 첫 빌드

Gradle 배포 ZIP과 의존성 캐시는 Git에서 제외됩니다. 첫 빌드에는 프로젝트와 같은 릴리스의 **Togate STS 0.7.1** 또는 해당 오프라인 runtime이 필요합니다. STS로 가져오기 전에 클론한 폴더에서 PowerShell로 실행합니다.

```powershell
# 바탕 화면의 togate-sts를 사용하면 경로 설정을 생략합니다.
# 다른 위치에 설치했다면 아래 줄의 주석을 풀고 실제 경로를 지정합니다.
# $env:TOGATE_RUNTIME = 'D:\tools\togate-sts\dropins\togate\runtime'
.\build.cmd clean build
```

`build.cmd`는 `TOGATE_RUNTIME`이 없으면 `%USERPROFILE%\Desktop\togate-sts\dropins\togate\runtime`을 찾습니다. 이 폴더에는 `togate-starter-0.7.1.jar`, `gradle/gradle-9.9.2-bin.zip`, `gradle-user-home`이 있어야 합니다. ZIP이나 의존성 캐시 폴더가 없으면 `--bootstrap`으로 프로젝트에 복구하고 JDK와 STS 설정을 기록합니다. 이후 빌드는 준비된 파일을 재사용합니다. `gradlew.bat`을 직접 실행하면 이 복구 단계를 건너뜁니다.

## 오프라인 빌드

Windows의 `build.cmd`는 `TOGATE_JAVA_HOME`을 우선 사용하며, 명시한 경로가 잘못되면 오류로 종료합니다. 이 변수가 비어 있으면 `JAVA_HOME`, `.togate/java-home.txt`에 기록된 경로 순서로 확인합니다. 첫 복구 시 두 경로 모두 사용할 수 없으면 runtime에 포함된 `jdk`를 사용합니다. JDK 21 이상이 필요하며 `bin/java.exe`와 `bin/javac.exe`가 모두 있어야 합니다. Linux/macOS에서는 [수동 복구 절차](#clone-후-복구와-업그레이드-검토)를 먼저 진행합니다. `build.sh`는 `TOGATE_JAVA_HOME`을 우선 사용하고, 두 환경변수가 모두 비어 있으면 기록된 경로를 사용합니다.

```powershell
.\build.cmd clean build
.\build.cmd bootRun
```

`build.cmd`·`build.sh`는 항상 `--offline`과 `.togate/gradle-user-home`을 사용합니다. Wrapper는 포함된 로컬 Gradle ZIP을 사용하며 `--offline` 없는 직접 Gradle 호출은 거부합니다. Wrapper 배포 ZIP의 별도 SHA 검증은 설정하지 않습니다. 추적 manifest의 해시는 생성 파일의 기준 상태와 현재 상태를 비교하는 용도입니다.

선택한 JDK 경로는 `gradle.properties`에도 기록합니다. 다른 PC로 옮기면 이 경로와 `.togate/java-home.txt`를 함께 수정합니다. Wrapper는 빌드 스크립트가 선택한 JDK로 실행되며 Gradle 데몬은 `org.gradle.java.home`을 따릅니다. 의존성 버전을 바꿀 때는 호환되는 캐시를 먼저 준비해 반입합니다.

## STS

첫 빌드 후 **Import > Gradle > Existing Gradle Project**에서 프로젝트를 가져옵니다. 이미 가져온 경우 프로젝트를 우클릭하고 **Gradle > Refresh Gradle Project**를 실행합니다. Gradle 설정에서 Wrapper, Offline 모드, Gradle User Home(`<프로젝트 경로>/.togate/gradle-user-home`), JDK 21을 확인합니다.

## 실행 환경

```powershell
java -jar build/libs/kiwoombank-0.1.0-SNAPSHOT.jar
java -jar build/libs/kiwoombank-0.1.0-SNAPSHOT.jar --togate.mode=dev
java -jar build/libs/kiwoombank-0.1.0-SNAPSHOT.jar --togate.mode=prod
```

모드를 지정하지 않으면 `local`을 사용합니다. 지원하는 모드는 `local`, `dev`, `prod`이며 환경변수로는 `TOGATE_MODE`를 사용합니다. `application.yml`은 공통 기능 설정 뒤에 선택한 `application_{mode}.yml`을 가져옵니다. `application_local.yml`, `application_dev.yml`, `application_prod.yml`에는 각 환경의 정책과 접속 설정을 직접 기록합니다. 생성 YAML은 이 네 파일뿐입니다. core와 선택 기능의 기본값은 주석과 기능 ID 정렬 순서를 유지하며 `application.yml`에 병합하고, 같은 키는 뒤의 값이 우선합니다. 환경 설정은 공통값을 덮어씁니다. 유지보수용 내부 템플릿은 기능별로 분리해 보관합니다. 빈 값·잘못된 모드·모드와 충돌하는 환경 프로필은 시작 오류로 처리합니다.

## 샘플 API

- `GET /api/sample`: 적용 모드를 포함한 공통 성공 JSON을 반환합니다.
- `POST /api/sample`에 `{"name":"Togate"}` 전달: 샘플 서비스 응답을 반환합니다.
- `GET /api/sample/error`: 사용자 응답 코드 ENUM을 사용하는 HTTP 404 응답을 반환합니다.
- `GET /api/sample/failure`: 내부 내용을 제외한 공통 HTTP 500 오류를 반환하고 상세 내용은 서버 로그에 남깁니다.

각 응답에는 `X-Request-Id`가 있으며 외부에서 전달한 ID는 core가 검사합니다. 요청 시작·업무 실행/SQL·요청 종료는 같은 ID를 사용합니다. 요청 본문과 인증 헤더는 기록하지 않습니다. 선택 기능인 Validation은 빈 이름을 거부하며 AOP는 별도의 서비스 실행 시간 측정 예제를 제공합니다.

Log4j2는 항상 포함되며 SLF4J와 JUL 로그도 같은 구현체로 연결합니다. 별도의 로그 기능을 선택할 필요가 없습니다. 모든 기능 조합에서 Logback과 역방향 Log4j-to-SLF4J 브리지를 제외합니다. SDK·Utils 선택 여부와 관계없이 Log4j 모듈은 BOM 2.26.1을 사용합니다.

`local`은 로컬 디버깅을 위해 HTTP 쿼리 파라미터와 SQL·바인딩 값을 원문으로 기록합니다. `dev`는 HTTP 민감 필드·개인정보를 마스킹하고 경로 값 대신 매핑 템플릿을 기록하며 모든 SQL 바인딩 값과 SQL 리터럴·주석을 가립니다. 위치 기반 바인딩 값에는 민감도를 판별할 신뢰할 만한 필드 이름이 없기 때문입니다. `local`·`dev`는 기본으로 SQL을 정렬하며(`togate.core.logging.sql.format: true`) 바인딩 인덱스와 SQL 자리표시자는 구분합니다. 로그 크기 제한은 설정할 수 있습니다. `prod`는 쿼리 값·SQL 원문·바인딩 값 없이 요청/실행/SQL 메타데이터를 기록합니다. `dev`·`prod`는 예외 메시지를 제외하고 예외 유형과 스택 프레임을 유지합니다(`togate.core.exception.include-message: false`). 공통 SQL 정책을 사용하도록 프레임워크 SQL 로거와 MyBatis 직접 로그는 비활성화합니다. 업무 코드나 드라이버에 별도로 추가한 로그는 따로 검토합니다.

`prod`는 `log4j2-prod.xml`을 선택하고 `LOG_FILE`에 Logstash JSON을 기록합니다. 기본 경로는 `./logs/kiwoombank.log`입니다. 보관 파일은 `<LOG_FILE>.archive`에 저장하며 날짜 변경 또는 10MB 도달 시 롤링하고 30일·총 2GB 한도로 정리합니다. `application_prod.yml`의 `togate.core.logging.file`에서 조정합니다. 보관 기간·로그 접근 권한·수집 정책은 조직의 감사 요구에 맞춰 정합니다.

## 유지보수

업무 응답 코드 ENUM은 `ResponseCode`를 구현해 확장하고 업무 오류는 `TogateException`으로 연결합니다. 공통 구현은 core JAR에 두고 프로젝트별 설정과 확장은 이 프로젝트에서 관리합니다. 생성 결과는 업무 프로젝트의 소유이며 다시 생성해 기존 파일을 자동으로 덮어쓰지 않습니다.

생성된 샘플 테스트는 외부 서비스에 접속하지 않습니다. 선택한 DB·브로커·인프라 기능을 시작하려면 `FEATURES.md`의 환경변수가 필요할 수 있습니다. 해당 서비스의 통합 테스트는 별도로 추가합니다. 기록된 검증 범위는 `GENERATED.md`와 반입한 runtime의 의존성·CVE 보고서를 확인합니다.


## clone 후 복구와 업그레이드 검토

`.togate-project.properties`, `gradle.lockfile`, `buildscript-gradle.lockfile`, `gradle/dependency-inventory.json`을 소스와 함께 커밋합니다. 생성기는 최종 프로젝트를 게시하기 전에 의존성 잠금을 오프라인으로 준비합니다. manifest에는 PC 경로나 비밀값 없이 버전·선택 기능·생성 파일 해시를 기록합니다.

clone한 애플리케이션은 같은 릴리스의 생성기 JAR와 runtime으로 복구합니다.

```powershell
java -jar C:/Togate/runtime/togate-starter-0.7.1.jar --bootstrap . --runtime C:/Togate/runtime --java-home "C:/Program Files/Java/jdk-21"
java -jar C:/Togate/runtime/togate-starter-0.7.1.jar --doctor .
java -jar C:/Togate/runtime/togate-starter-0.7.1.jar --upgrade . --runtime C:/Togate/runtime --java-home "C:/Program Files/Java/jdk-21" --dry-run
```

`--bootstrap`은 로컬 캐시·배포 도구·보고서 파일과 JDK·Buildship 설정만 복구합니다. 소스·라이브러리 JAR·잠금 파일은 보존하며 버전/라이브러리 불일치·링크·기존 캐시 파일 충돌은 거부합니다. 다른 로컬 설정 키도 유지합니다. 되돌리기까지 실패하면 오류에 표시된 복구용 백업을 보관합니다. `--doctor`는 정적 진단을 JSON으로 보고하며 정상 종료 코드는 0, 오류는 2입니다. 실제 빌드·인프라 검사는 별도로 수행합니다.

`--upgrade`는 `--dry-run`을 필수로 사용합니다. 임시 후보 프로젝트를 생성·검증한 뒤 이 프로젝트를 바꾸지 않고 갱신 대상과 업무 수정 충돌을 보고합니다. 버전 업그레이드는 새 릴리스의 생성기와 runtime을 함께 사용합니다. 추적 manifest가 없는 기존 프로젝트는 검토된 마이그레이션 후에 유지보수 명령을 사용할 수 있습니다.

`.togate/dependency-inventory.json`은 준비 runtime의 승인 좌표이며, 형상 관리하는 `gradle/dependency-inventory.json`은 이 프로젝트의 실제 해석 좌표입니다. 추적 잠금 파일이 없으면 빌드 전에 형상 관리에서 복구합니다.
