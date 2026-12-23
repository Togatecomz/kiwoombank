package com.kiwoombank.web.business.utils;

import com.togate.framework.utils.convert.Conversions;
import com.togate.framework.utils.json.JsonUtils;
import com.togate.framework.utils.masking.Masking;
import com.togate.framework.utils.pagination.TogatePage;
import com.togate.framework.utils.pagination.TogatePageRequest;
import com.togate.framework.utils.sanitize.HtmlEscapes;
import com.togate.framework.utils.tabular.CsvCodec;
import com.togate.framework.utils.tabular.ExcelCodec;
import com.togate.framework.utils.tabular.TableData;
import java.util.List;
import java.util.Map;
import tools.jackson.core.type.TypeReference;

/**
 * 공통 유틸 사용 예제입니다. 업무 서비스에서 JsonUtils Bean을 받아 이 패턴을 적용합니다.
 * JSON 변환은 Bean Validation을 실행하지 않으며 HTML 정제는 저장 서비스에서도 수행해야 합니다.
 * 정제/DB별 페이징의 전체 예제는 생성 프로젝트 docs/TOGATE_UTILS.md를 참고합니다.
 */
public final class UtilsExamples {
    private final JsonUtils json;
    public UtilsExamples(JsonUtils json) { this.json = json; }


    public record Item(long id, String name) {}
    public String toJson(Item item) { return json.toJson(item); }
    public Item toDto(String source) { return json.fromJson(source, Item.class); }
    public Map<String, Object> toMap(Item item) { return json.toMap(item); }
    public Item mapToDto(Map<String, Object> source) { return json.convert(source, Item.class); }
    public List<Item> readItems(String source) { return json.fromJson(source, new TypeReference<List<Item>>() {}); }
    public Integer toInteger(String value) { return Conversions.toInteger(value); }
    public String displayPhone(String value) { return Masking.phone(value); }
    /** 일반 텍스트를 HTML 본문/따옴표로 감싼 일반 속성에 표시할 때 한 번 적용합니다. */
    public String escapeHtmlText(String value) { return HtmlEscapes.escape(value); }
    /** escape한 것으로 알고 있는 값만 한 번 복원합니다. 복원 결과는 다시 표시 문맥에 맞게 보호합니다. */
    public String restoreEscapedText(String value) { return HtmlEscapes.unescape(value); }
    public byte[] exportCsv(TableData values) { return new CsvCodec().write(values); }
    public TableData importOwnCsvExport(byte[] source) { return new CsvCodec().readExport(source); }
    public TableData importExternalCsv(byte[] source) { return new CsvCodec().read(source); }
    public byte[] exportExcel(TableData values) { return new ExcelCodec().write(values); }
    public TableData importExcel(byte[] source) { return new ExcelCodec().read(source); }

    /** 실제 DB에서는 같은 검색 조건으로 목록과 COUNT를 조회하고 고유 ID를 포함한 안정적인 순서를 사용합니다. */
    public TogatePage<Item> page(List<Item> selectedRows, int number, int size, long total) {
        return TogatePage.of(selectedRows, TogatePageRequest.of(number, size), total);
    }
}
