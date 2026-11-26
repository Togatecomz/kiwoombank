@echo off
setlocal EnableExtensions DisableDelayedExpansion
for /f "tokens=2 delims=:" %%C in ('chcp') do set "TOGATE_BUILD_PREVIOUS_CP=%%C"
chcp 65001 >nul
set "TOGATE_BUILD_PUSHED="
goto togate_build_main

:togate_build_finish
if defined TOGATE_BUILD_PUSHED popd
if defined TOGATE_BUILD_PREVIOUS_CP chcp %TOGATE_BUILD_PREVIOUS_CP% >nul
exit /b %TOGATE_EXIT_CODE%

:togate_build_main
rem 오프라인 빌드 진입점입니다. 한글 주석을 읽기 전에 UTF-8 코드 페이지로 전환하고 종료 시 원래 값으로 복구합니다.
rem 환경변수 변경은 setlocal 범위이며 Gradle 종료 코드는 코드 페이지 복구 후에도 그대로 반환합니다.
rem 명시한 TOGATE_JAVA_HOME을 먼저 확인하고, 없으면 상속된 JAVA_HOME을 확인합니다.
if defined TOGATE_JAVA_HOME set "JAVA_HOME=%TOGATE_JAVA_HOME:"=%"
call :togate_build_validate_java_home
if not errorlevel 1 goto togate_build_run
if defined TOGATE_JAVA_HOME (
  echo Set TOGATE_JAVA_HOME to a JDK 21 or newer with bin\java.exe and bin\javac.exe. 1>&2
  set "TOGATE_EXIT_CODE=2"
  goto togate_build_finish
)
rem 상속된 경로를 사용할 수 없으면 생성 시 기록한 프로젝트 JDK를 확인합니다.
set "JAVA_HOME="
if exist "%~dp0.togate\java-home.txt" set /p "JAVA_HOME="<"%~dp0.togate\java-home.txt"
call :togate_build_validate_java_home
if errorlevel 1 (
  echo Set JAVA_HOME or TOGATE_JAVA_HOME to a JDK 21 or newer, or update .togate\java-home.txt. 1>&2
  set "TOGATE_EXIT_CODE=2"
  goto togate_build_finish
)

:togate_build_run
rem 호출 위치와 관계없이 프로젝트 루트에서 Wrapper를 실행하고 원래 디렉터리로 돌아갑니다.
pushd "%~dp0"
if errorlevel 1 (
  set "TOGATE_EXIT_CODE=1"
  goto togate_build_finish
)
set "TOGATE_BUILD_PUSHED=1"
rem 로컬 ZIP·프로젝트 준비 캐시·오프라인 플래그를 유지하고 사용자가 전달한 작업 인자를 그대로 이어 줍니다.
call "%~dp0gradlew.bat" --offline --gradle-user-home "%~dp0.togate\gradle-user-home" %*
set "TOGATE_EXIT_CODE=%ERRORLEVEL%"
goto togate_build_finish

:togate_build_validate_java_home
if not defined JAVA_HOME exit /b 1
rem Gradle Wrapper와 같이 경로를 감싼 따옴표를 제거합니다.
set "JAVA_HOME=%JAVA_HOME:"=%"
if not defined JAVA_HOME exit /b 1
if not exist "%JAVA_HOME%/bin/java.exe" exit /b 1
if not exist "%JAVA_HOME%/bin/javac.exe" exit /b 1
exit /b 0

rem 사용 예시: build.cmd clean build
rem JDK 경로 예시: set TOGATE_JAVA_HOME=C:\Tools\jdk-21
