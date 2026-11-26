package com.kiwoombank.web.business.sample.mapper;

import org.apache.ibatis.annotations.Mapper;

/**
 * SQL은 src/main/resources/mappers/sample/DatabaseProbeMapper.xml에서 관리합니다.
 * XML namespace는 이 인터페이스의 전체 이름, statement id는 메서드 이름과 일치시킵니다.
 * 업무 조회는 XML에 추가하고 문자열 조합 대신 MyBatis 파라미터 바인딩을 사용합니다.
 */
@Mapper
public interface DatabaseProbeMapper {
    /** DB별 XML 쿼리를 명시적으로 실행해 1을 반환합니다. 시작 시 자동 호출하지 않습니다. */
    int ping();
}
