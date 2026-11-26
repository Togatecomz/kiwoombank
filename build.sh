#!/bin/sh
# 오프라인 빌드 진입점입니다. STS 동기화도 같은 프로젝트 캐시와 JDK 21을 사용해야 합니다.
# 정의되지 않은 필수 변수나 명령 실패 시 중단합니다.
set -eu
# 호출 위치와 관계없이 이 스크립트가 있는 프로젝트 루트에서 실행합니다.
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
# TOGATE_JAVA_HOME을 JAVA_HOME보다 우선하여 프로젝트의 JDK를 명시할 수 있게 합니다.
if [ -n "${TOGATE_JAVA_HOME:-}" ]; then export JAVA_HOME="$TOGATE_JAVA_HOME"; fi
# 실행 환경에 JAVA_HOME이 없으면 생성 시 기록한 JDK 경로를 읽습니다. 다른 PC에서는 경로를 갱신합니다.
if [ -z "${JAVA_HOME:-}" ] && [ -f .togate/java-home.txt ]; then
  JAVA_HOME=$(cat .togate/java-home.txt)
  export JAVA_HOME
fi
# JDK 경로를 확보하지 못하면 실패하며 JDK를 네트워크에서 자동 설치하지 않습니다.
if [ -z "${JAVA_HOME:-}" ]; then
  echo 'Set JAVA_HOME or TOGATE_JAVA_HOME to JDK 21 or newer.' >&2
  exit 2
fi
# 프로젝트 전용 준비 캐시와 로컬 Gradle 배포본으로 실행합니다. 모든 작업 인자를 보존하고 Gradle 종료 코드를 그대로 반환합니다.
exec ./gradlew --offline --gradle-user-home "$PWD/.togate/gradle-user-home" "$@"

# 사용 예시: ./build.sh clean build
# JDK 지정 예시: export TOGATE_JAVA_HOME=/opt/jdk-21
