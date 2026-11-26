package com.kiwoombank.web.config;

import com.togate.framework.core.code.CoreResponseCode;
import com.togate.framework.core.exception.ExceptionMapper;
import com.togate.framework.core.exception.TogateException;
import com.togate.framework.utils.convert.ConversionException;
import com.togate.framework.utils.json.JsonConversionException;
import com.togate.framework.utils.sanitize.SanitizationException;
import com.togate.framework.utils.tabular.TabularException;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 입력 변환/정제 실패를 기존 공통 400 응답에 연결합니다. 출력 직렬화 오류는 서버 오류로 처리합니다. */
@Configuration(proxyBeanMethods = false)
public class UtilsConfig {
    @Bean
    ExceptionMapper utilsInputExceptionMapper() {
        return error -> error instanceof ConversionException || error instanceof JsonConversionException json && json.isInputFailure()
                || error instanceof SanitizationException || error instanceof TabularException
            ? Optional.of(new TogateException(CoreResponseCode.INVALID_REQUEST)) : Optional.empty();
    }
}
