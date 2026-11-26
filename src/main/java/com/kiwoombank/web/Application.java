package com.kiwoombank.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 생성 프로젝트의 실행 진입점입니다. 이 패키지 아래의 업무 서비스와 설정을 자동 검색합니다.
 * 환경 선택은 application.yml의 togate.mode와 환경별 import가 담당합니다.
 * 실행 예: java -jar app.jar --togate.mode=dev
 * 업무 기능은 business 하위 패키지에 추가하며 별도 검색 범위가 필요할 때만 스캔 설정을 확장합니다.
 */
@SpringBootApplication
public class Application {
    /**
     * 명령행 인자를 Spring Boot에 전달해 내장 Servlet 서버를 시작합니다.
     * 예: 운영 실행 인자는 --togate.mode=prod로 지정하고 비밀번호는 환경변수로 공급합니다.
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
