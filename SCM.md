# Git 기본 설정

이 프로젝트는 새 로컬 Git 저장소로 초기화되었으며 기본 브랜치는 `main`입니다. 생성기는 초기 커밋·원격 연결·push를 수행하지 않습니다. Git 2.28 이상 CLI가 필요합니다. 회사 사용자 이름·이메일·원격 주소는 생성 코드나 배포본에 넣지 않습니다.

`.gitignore`는 `.togate`, `.gradle`, `build`, `logs`, `uploads`, `secrets`, `.env`, PC별 Gradle 설정과 IDE 메타데이터를 제외합니다. SDK 업로드는 프로젝트 외부의 비공개 절대 경로를 권장하며, 프로젝트 내부의 표준 `uploads`를 택한 경우에도 파일이 커밋되지 않게 합니다. `gradle/distributions`의 대용량 로컬 Gradle ZIP도 제외합니다. `gradle/wrapper/gradle-wrapper.jar`와 프로젝트의 `lib/*.jar`, `libs/*.jar`는 기본적으로 관리 대상입니다. SDK JAR을 반입·버전 관리할 때 회사 배포·라이선스 정책에 따라 검토합니다.

`.gitattributes`는 텍스트·바이너리와 LF/CRLF 기준을 정의합니다. 회사 줄 끝 정책에 맞춰 이 파일을 수정합니다. 개인 전역 Git 설정은 생성기가 변경하지 않습니다.

```powershell
# 예시입니다. 실제 회사 계정으로 프로젝트에만 설정합니다.
# git config --local user.name "회사 사용자 이름"
# git config --local user.email "user@example.internal"

# 먼저 추가 파일을 확인합니다. 캐시·비밀번호·토큰이 포함되지 않았는지 검토합니다.
# git status --short
# git add .
# git diff --cached --stat
# git commit -m "[INIT] 프로젝트 초기 구성"

# 원격 연결은 사용자가 주소와 권한을 확인한 후 명시적으로 수행합니다.
# git remote add origin <회사 저장소 URL>
# git push -u origin main
```

프로젝트 생성은 오프라인이지만 원격 clone/fetch/push는 원격 저장소의 네트워크와 인증을 필요로 합니다. `.togate-project.properties`, 두 Gradle 잠금 파일과 `gradle/dependency-inventory.json`을 소스와 함께 추적합니다. 새 PC에서는 일치하는 생성기/runtime의 `--bootstrap`으로 로컬 Gradle ZIP·캐시와 JDK·Buildship 설정을 복구합니다. 명령과 `--doctor`·업그레이드 검토 절차는 [README.md](README.md)를 확인합니다.
