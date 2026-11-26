package com.kiwoombank.web.config;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * business 하위에서 Mapper 어노테이션이 있는 인터페이스만 MyBatis Mapper로 등록합니다.
 * 업무 예: business.order.mapper.OrderMapper 인터페이스에 Mapper를 붙이고 서비스에 주입합니다.
 * XML 예: src/main/resources/mappers/order/OrderMapper.xml을 만들고 인터페이스의 전체 이름을 namespace로 사용합니다.
 * 생성된 DatabaseProbeMapper의 ping SQL도 mappers/sample/DatabaseProbeMapper.xml에 있습니다.
 * XML 검색 위치와 camel-case/timeout 정책은 application.yml에서 변경합니다.
 * Oracle 선택 시 생성된 확인용 SQL은 dual을 사용합니다. 실제 SQL과 타입 매핑도 사용하는 DB에 맞춥니다.
 */
@Configuration(proxyBeanMethods = false)
@MapperScan(basePackages = "com.kiwoombank.web.business", annotationClass = Mapper.class)
public class MyBatisConfig {}
