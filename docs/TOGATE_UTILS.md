# Togate Utils — 0.7.1

STS의 **Togate Utils** 또는 CLI `--features togate-utils`를 선택하면 `libs/togate-utils-0.7.1.jar`, jsoup/Apache POI 의존성, `application.yml`의 `togate.utils` 설정, 사용 예제와 이 문서를 생성합니다. SDK와 DB는 선행 의존성이 아닙니다. SDK를 함께 선택해도 각 JAR의 공개 타입과 정책은 독립적입니다. Excel 입출력을 위해 POI 6.0.0/full schemas와 준비 목록의 commons-compress/commons-lang3 버전을 명시합니다.

기준은 JDK 21, Spring Boot MVC 4.1.2, Jackson 3입니다. `com.togate.framework.utils` 아래의 패키지를 사용합니다. 설정의 `togate.utils.enabled=false`는 자동 구성 Bean과 MVC 연동을 끕니다. 정적 함수에는 Bean이 필요 없습니다. 외부 서비스에 자동 접속하지 않습니다.

## JSON과 DTO/Map

`JsonUtils` Bean은 호스트의 `ObjectMapper`를 주입받아 필드명·날짜·모듈 정책을 공유합니다. 전역 Mapper 설정을 수정하지 않습니다.

```java
String text = json.toJson(dto);
OrderDto dto = json.fromJson(text, OrderDto.class);
Map<String, Object> map = json.readMap(text);
OrderDto restored = json.convert(map, OrderDto.class);
Map<String, Object> mapped = json.toMap(dto);
List<OrderDto> list = json.fromJson(arrayJson,
    new tools.jackson.core.type.TypeReference<List<OrderDto>>() {});
```

`fromJson/readMap`은 JSON 파싱이고 `convert/toMap`은 객체 변환입니다. `toJson(null)`은 `"null"`, 참조 타입의 JSON null과 객체 변환 null은 null을 반환합니다. JSON 문자열 자체가 null이거나 입력/출력이 설정한 문자 수를 초과하면 실패합니다. 기본 `togate.utils.json.max-characters`는 500000입니다. 오류에 원문을 포함하지 않습니다. 변환은 Bean Validation을 실행하지 않습니다. Map의 숫자·날짜 Java 타입이 원본 DTO와 완전히 같게 보존되는 것은 아니며 Mapper 정책을 따릅니다.

## 자료형 변환과 포맷팅

```java
Integer n = Conversions.toInteger("123");
Double amount = Conversions.toDouble("12.5");
Character letter = Conversions.toCharacter("가");
Long id = Conversions.convert("42", Long.class);
Integer optional = Conversions.nullable(null, Integer.class);
Integer fallback = Conversions.orDefault(null, Integer.class, 0);
String decimal = Formats.decimal(new BigDecimal("12.345"), 2, RoundingMode.HALF_UP);
String date = Formats.date(LocalDate.of(2026, 11, 6), "uuuu-MM-dd", Locale.KOREA);
```

8개 primitive/wrapper, String/CharSequence/char[], BigInteger/BigDecimal, Enum, UUID, java.time과 기존 Date 변환을 제공합니다. 지원하지 않는 조합은 `ConversionException`으로 거부합니다. 기본 변환은 null·정수 범위 초과·소수부 손실·비정상 실수·잘못된 boolean을 숨기지 않습니다. nullable과 orDefault는 null의 처리만 명시적으로 선택하며 잘못된 값은 기본값으로 숨기지 않습니다. float/double의 IEEE 754 표현 반올림은 발생할 수 있습니다. `char`는 UTF-16 한 단위이며 전체 유니코드 문자는 `toCodePoint`를 사용합니다. 문자와 바이트는 `encode/decode`에 Charset을 명시하고 Base64는 별도 인코딩 API를 사용합니다.

사용자 타입은 불변 `ConversionService().with(Source.class, Target.class, function)`으로 확장합니다. DTO/Map/List의 구조 변환은 JSON 서비스를 사용합니다. 날짜는 허용 패턴·Locale·ZoneId를 명시하고 잘못된 날짜를 거부합니다. 숫자 포맷은 scale과 RoundingMode를 지정합니다. 포맷팅은 값을 표시하는 동작이며 자료형 파싱과 구분합니다.

원시 숫자 변환은 유효 자릿수10000과 절대 scale10000을 상한으로 두어 거대한 지수 확장을 거부합니다. 문자열에는 부호·소수점·지수 표기를 위한32자 여유가 있고, 포맷 역파싱은 그룹 구분을 포함한 별도 길이 한도를 사용합니다. Date 변환은 밀리초 미만, SQL Time 변환은 초 미만 정밀도가 손실되면 거부합니다. Timestamp의 로컬 날짜/시간 해석에는 명시적 ZoneId를 받는 함수를 사용합니다. SQL Date/Time의 LocalDate/LocalTime 연계는 JDK의 로컬 값 의미를 따르며 타임라인/epoch 변환과 구분합니다.

## 마스킹과 문자열

```java
Masking.name("홍길동");            // 홍*동
Masking.phone("010-1234-5678");    // 010-****-5678
Masking.email("hong@example.com");
Masking.account(accountNumber);
Masking.card(cardNumber);
Masking.identifier(identifier);
Masking.keep(value, 2, 2);
Masking.range(value, 1, 3);
```

마스킹은 화면/로그에 전달하는 값에 명시 적용합니다. 저장할 원본을 자동 변경하지 않습니다. 짧거나 잘못된 형식은 원문 노출 대신 안전하게 가립니다. 일반 문자열의 인덱스는 사람이 보는 문자 경계를 사용하여 결합 문자와 이모지를 자르지 않습니다. null은 null을 보존합니다. 남기는 자릿수는 회사 정책에 맞춰 기본 함수로 조합합니다. `Texts`는 null/blank 기본값과 공백 정리를 제공합니다.

## HTML과 파라미터별 정제

`SanitizationService`의 정책은 `plain-text`, `search-text`, `html-escape`, `basic-rich-text`, `editor-html`입니다. plain/search는 일반 텍스트 정리이며 HTML 출력 안전성을 보장하는 정책이 아닙니다. HTML 태그를 글자 그대로 표시하려는 값에는 `html-escape`를 선택합니다. HTML을 허용하는 필드는 rich-text/editor 정책을 선택합니다. 기본 HTML 정책은 좁은 태그/속성/URL 허용 목록을 사용하고 에디터 정책은 수식/서식/미디어 규칙을 제공합니다.

```java
String safe = sanitation.sanitize(request.bodyHtml(), "basic-rich-text");
repository.save(new Article(request.title(), safe));

record ArticleRequest(
    String title,
    @Sanitize(policy = "basic-rich-text") String bodyHtml,
    @SanitizeElements(policy = "search-text") List<String> tags) {}

// @RequestParam과 중복 사용하지 않습니다. query/form의 지정 파라미터만 처리합니다.
@GetMapping("/search")
Object search(@SanitizedParam(name = "keyword", policy = "search-text") String keyword) { /* ... */ }
```

HTML 엔티티 변환은 다음처럼 지정 파라미터와 DTO 필드에 적용합니다.

```java
@GetMapping("/comment")
Object comment(@SanitizedParam(name = "text", policy = "html-escape") String text) { /* ... */ }

record CommentRequest(@Sanitize(policy = "html-escape") String text) {}

String encoded = sanitation.sanitize("<script>alert('x')</script>", "html-escape");
// &lt;script&gt;alert(&#39;x&#39;)&lt;/script&gt;
String displayed = HtmlEscapes.escape(rawText); // Spring 밖에서도 사용할 수 있는 정적 함수
String original = HtmlEscapes.unescape(displayed); // 이 인코더의 결과임을 아는 경계에서 한 번 복원
```

`html-escape`는 `&`, `<`, `>`, `"`, `'`를 각각 `&amp;`, `&lt;`, `&gt;`, `&quot;`, `&#39;`로 한 번의 순회에서 변환합니다. HTML 본문 텍스트 또는 따옴표로 감싼 일반 속성 값에 삽입할 때 마크업 실행을 막는 인코딩입니다. JavaScript/CSS 코드나 URL 속성의 안전성은 해당 문맥에 맞는 별도 검증/인코딩이 필요합니다.

원시 입력을 기준으로 정확히 한 번 적용합니다. 원문의 `&lt;`도 문자 그대로 보존하기 위해 `&amp;lt;`로 바꾸며, 이미 변환한 값을 다시 변환하면 엔티티가 한 단계 더 이스케이프됩니다. JSON 응답의 문자열 파싱은 이 HTML 인코딩을 해제하지 않습니다. 화면 템플릿이 자동으로 HTML 인코딩하는 경우에는 원시 텍스트를 그 템플릿에 전달하도록 경계를 정합니다. 기본 plain/search 정책과 모든 JSON 문자열을 일괄 변경하지 않습니다.

`HtmlEscapes.unescape`는 escape가 만드는 다섯 엔티티만 한 번 해제합니다. 따라서 `unescape(escape(raw))`는 원문을 복원하고 `&amp;lt;`는 `&lt;`까지만 해제합니다. 일반 HTML 엔티티 전체를 추측해서 재귀 해독하지 않습니다. 복원 결과는 HTML로 실행 가능한 원문일 수 있으므로 자동 입력 정제 정책에는 등록하지 않습니다. CSV/Excel 코덱도 HTML 인코딩 여부를 추측하거나 자동 해제하지 않습니다.

일반 class DTO도 필드에 같은 어노테이션을 붙입니다. 기본 생성자와 getter/setter 등 Jackson이 사용할 수 있는 접근 경로를 제공합니다.

```java
public class ArticleRequest {
    @Sanitize(policy = "html-escape")
    private String title;

    @Sanitize(policy = "basic-rich-text")
    private String bodyHtml;

    public ArticleRequest() {}
    public String getTitle() { return title; }
    public void setTitle(String value) { title = value; }
    public String getBodyHtml() { return bodyHtml; }
    public void setBodyHtml(String value) { bodyHtml = value; }
}
```

`@Valid @RequestBody ArticleRequest`로 받으면 해당 필드를 정제한 뒤 Bean Validation을 적용합니다. `new ArticleRequest()`나 setter를 직접 호출하는 일반 Java 작업에는 Jackson 정제가 자동 실행되지 않으므로 저장 서비스에서도 필요한 정책을 명시 적용합니다.

Jackson 3 속성별 연동은 지정한 DTO 필드/record component만 정제하며 중첩 DTO에도 적용합니다. `@SanitizeElements`는 List<String>/String[]/Map<String,String>의 값에 적용하고 Map 키는 유지합니다. query/form의 String/List/String[]은 `@SanitizedParam`을 사용합니다. ModelAttribute의 지정 필드에는 binder 연동을 사용합니다. 인증 헤더·경로·비밀번호·토큰을 전역 변형하지 않습니다. JSON 역직렬화/바인딩에서 정제한 다음 Bean Validation이 실행됩니다.

`TRANSFORM`은 정책을 적용한 값을 반환하고, `REJECT`는 금지된 내용이 있으면 오류로 처리합니다. HTML 출력 따옴표 정규화처럼 무해한 직렬화 차이만으로 거부하지 않습니다. null은 유지하므로 `@NotNull/@NotBlank` 검증을 함께 사용합니다. 사용자 `SanitizationPolicy` Bean은 같은 이름의 기본 정책을 교체할 수 있습니다. `sanitizeValues`는 JSON 유사 Map/List 트리의 문자열 값을 명시적으로 정제한 복사본을 반환하며 순환 참조를 거부합니다. 기본 입력/출력 문자수 500000, 트리 깊이 64, 노드수 50000입니다. sanitize.max-characters의 유효 범위는1..500000이며 반복 값/명시 트리의 입력과 정제 결과 합계에도 제한을 적용합니다.

정제 API를 먼저 호출했다는 클라이언트 주장을 신뢰하지 말고 실제 저장 서비스에서 다시 같은 정책을 적용합니다. 생성 `UtilsConfig`는 직접 호출한 정제/자료형/JSON 입력 파싱·변환 오류를 기존 공통 `CORE-0400` 응답에 연결합니다. JSON 출력 직렬화 실패는 서버 오류로 유지합니다. 요청 원문은 오류 응답에 넣지 않습니다.

## 페이지 조회

```java
@GetMapping("/orders")
Object orders(@TogatePageable(allowedSort = {"id", "name"}) TogatePageRequest page) {
    // GET /orders?page=1&size=20&sort=name,asc&sort=id,asc
    // 저장소에는 검증된 컬럼 매핑과 바인딩된 값을 전달합니다.
    List<OrderDto> rows = repository.find(page);
    long total = repository.count();
    return responses.success(TogatePage.of(rows, page, total));
}
```

페이지는 1부터 시작하고 기본 크기20, 최대500, 최대 offset1000000입니다. `TogatePageRequest.offset()`과 `zeroBasedPage()`를 제공합니다. 허용하지 않은 정렬·중복/잘못된 값·범위 초과는 400입니다. SQL 식별자는 업무별 고정 허용 목록에서 매핑하고 값은 바인딩합니다. 같은 값이 있는 정렬에는 고유 ID를 보조 정렬로 둡니다.

JDBC/MyBatis는 DB별 제한 구문과 동일한 검색 조건의 COUNT를 명시적으로 구현합니다. 예: PostgreSQL/MySQL/H2는 LIMIT/OFFSET, Oracle은 OFFSET/FETCH. JPA 선택 프로젝트는 `PageRequest.of(page.zeroBasedPage(), page.size(), validatedSort)`로 변환합니다. 자동 SQL 재작성이나 JPA 선행 의존성은 없습니다. 전체 건수가 필요 없는 대량 순회에는 별도의 cursor 조회를 고려합니다.

SDK Grid 응답은 `new com.togate.modules.data.domain.PageResult(Math.toIntExact(Math.max(1L, result.totalPages())), result.totalElements(), rowsAsMaps)`로 변환합니다. SDK의 last_page는 빈 결과에도1이며 기존 계약을 유지합니다. Utils 자체는 SDK를 참조하지 않습니다.

## CSV/Excel 파일 입출력

파일 형식별 처리와 HTML 인코딩의 의미가 다르므로 `HtmlEscapes.excel` 대신 `tabular.CsvCodec`과 `tabular.ExcelCodec`을 사용합니다. 두 코덱은 직접 생성하거나 같은 타입의 Spring Bean을 주입받을 수 있습니다.

```java
TableData values = new TableData(List.of(
    List.of("이름", "입력값", "문자열 ID"),
    List.of("홍길동", "그는 \"안녕\" '친구'라고 말했다", "00123"),
    List.of("수식처럼 보이는 입력", "=1+1", "'=원래 작은따옴표")
));

byte[] csvBytes = csvCodec.write(values);
TableData csvRestored = csvCodec.readExport(csvBytes);
TableData externalCsv = csvCodec.read(uploadedCsv); // 외부 CSV에는 자동 접두 문자 해제를 하지 않습니다.

byte[] xlsxBytes = excelCodec.write(values);
TableData excelRestored = excelCodec.read(xlsxBytes);
// values.equals(csvRestored), values.equals(excelRestored)
```

`TableData`는 헤더를 자동 해석하지 않는 직사각형 문자열 행렬입니다. 첫 행을 헤더로 쓸 때도 직접 넣습니다. `[]`는 빈 표, `[[""]]`는 빈 문자열 셀 하나로 구분합니다. null 셀은 임의로 빈 문자열로 바꾸지 않고 거부합니다. 필요한 null 표기·DTO 필드 타입 변환은 애플리케이션에서 명시합니다.

### CSV

`write`는 UTF-8 BOM·CRLF 행 구분·모든 셀 인용과 RFC 4180의 `"`→`""` 처리를 사용합니다. 셀 내부의 큰따옴표·작은따옴표·쉼표·줄바꿈·공백·한글·이모지를 보존합니다. HTML 엔티티로 바꾸거나 따옴표를 삭제하지 않습니다.

Excel이 수식으로 해석할 수 있는 선두 문자/공백·제어문자 변형에는 작은따옴표 guard를 붙입니다. 원래 작은따옴표 선두에도 guard를 붙여 `=1`→`'=1`, `'=1`→`''=1`을 구분합니다. `readExport`는 이 코덱의 변경되지 않은 출력 형식(BOM·모든 셀 인용·CRLF·정규 guard)을 명시적으로 읽을 때만 정확히 한 guard를 제거합니다. CSV 자체에 인증 표식이 있는 것은 아니므로 외부 CSV를 자동으로 이 형식이라고 추측하지 않습니다. `read`는 외부 CSV의 작은따옴표와 수식 모양 문자열을 그대로 데이터로 읽고 실행하지 않습니다.

CSV는 셀 타입을 지정하지 못하므로 스프레드시트별 수식 해석·Excel에서 다시 저장한 후의 동작까지 보편적으로 보장할 수 없습니다. 사용자 입력을 Excel에 안전한 텍스트로 제공하려면 아래 XLSX 내보내기를 우선합니다. [RFC 4180](https://www.rfc-editor.org/rfc/rfc4180), [OWASP CSV Injection](https://owasp.org/www-community/attacks/CSV_Injection)

### Excel XLSX

`ExcelCodec.write`는 `.xlsx` 파일의 모든 셀을 명시적인 문자열 타입과 텍스트 서식으로 기록합니다. `=`, `+`, `-`, `@`로 시작해도 수식을 생성하지 않으며, 원래 작은따옴표나 선행 0을 보존합니다. 셀 값에 HTML 엔티티나 CSV guard를 넣지 않습니다. `read(write(values))`는 지원 범위의 원래 문자열 표를 복원합니다.

외부 파일 읽기는 XLSX의 단일 표시 시트에 한정하며, 수식은 평가하지 않고 거부합니다. 외부 숫자/날짜/불리언 셀은 표시 문자열로 읽으므로 외부 파일에서 이미 잃은 숫자 정밀도나 Java 타입은 복원하지 않습니다. 다중 시트·레거시 `.xls`·매크로·외부 링크·삽입 객체 등 지원하지 않는 구조는 조용히 누락시키지 않고 거부합니다.

기본 한도는 파일10MiB, 확장 ZIP64MiB, ZIP 항목256개, 행10000, 열256, 총셀100000, 셀당32767 UTF-16 단위입니다. ZIP/XML의 외부 참조와 과도한 확장을 검사합니다. XLSX에서 표현할 수 없는 문자/구조는 원문을 조용히 바꾸지 않고 거부합니다. `togate.utils.tabular.*` 또는 생성자의 `TableLimits`로 서버 자원에 맞는 한도를 지정합니다.

## 변환 API의 역방향 검토

값 복원과 원래 표기 복원을 구분합니다. 예를 들어 `"001"`→Integer1→String은 `"1"`이며 원래 자리수 표기를 알아낼 수 없습니다.

| 원문 → 변환 API | 역방향 | 검토 결과 |
|---|---|---|
| `HtmlEscapes.escape` | 새 `unescape` | 이 인코더의 다섯 엔티티를 한 번 해제하여 정확 복원 |
| CSV `write` | 새 `readExport` | 변경되지 않은 전용 내보내기 형식의 원문 셀 복원; 일반 파일은 `read` |
| XLSX `write` | 새 `read` | 지원하는 문자열 행렬의 원문 셀 복원 |
| JSON `toJson` | 기존 `fromJson(Class/TypeReference)` | 지정한 DTO/제네릭 타입으로 읽음; Mapper 정책의 손실은 복구 안 됨 |
| DTO `toMap` | 기존 `convert(target/TypeReference)` | 목표 타입 명시; 객체 동일성·세부 숫자 타입 자동 복원 아님 |
| 기본형/문자열/Enum/UUID `convert` | 기존 반대 타입 `convert` | 값의 의미 복원; 원래 문자열의 0·대소문자 표기는 복원 안 됨 |
| `toCodePoint` | 새 `fromCodePoint` | 전체 Unicode 문자 복원 |
| 목록 → 배열 | 새 `arrayToList` | 기본형/참조형 배열의 요소 타입 명시 변환 |
| 문자셋 `encode` | 기존 `decode` | 같은 Charset에서 엄격하게 복원 |
| 날짜/시간 `Formats.date` | 기존 `parseDate/Time/DateTime`, 새 `parseTemporal`/offset `parseInstant` | 같은 패턴·Locale와 필요한 타입/시간대 정보가 있을 때 파싱 |
| 숫자 `Formats.number` | 새 `parseNumber` | 같은 패턴·Locale의 정규형 표시값 파싱; 잘못된 그룹 구분 거부 |
| `Formats.decimal` | 기존 `Conversions.toBigDecimal` | 표시된 십진값 복원; 반올림 이전 값은 복원 불가 |
| Date/Instant/Timestamp/SQL Local 타입 | 기존 반대 변환 | 정밀도/시간대 조건을 지키는 범위에서 값 복원 |
| 마스킹·HTML 정제·공백 제거·기본값 대체·Set 중복 제거 | 추가하지 않음 | 정보가 삭제되는 의도적인 손실 변환이며 원문을 알아낼 수 없음 |
| 페이지 메타데이터/페이지 구간·문자열 검사 | 추가하지 않음 | 원문 인코딩이 아닌 계산/판정 |
| 사용자 `ConversionService.with` | 반대 타입 쌍의 변환기를 직접 등록 | 임의 사용자 함수의 역함수를 추측하지 않음 |

```java
String emoji = Conversions.fromCodePoint(Conversions.toCodePoint("😀"));
BigDecimal number = Formats.parseNumber("1,234.50", "#,##0.00", Locale.US);
OffsetDateTime date = Formats.parseTemporal("2026-11-06T09:00:00+09:00",
    "uuuu-MM-dd'T'HH:mm:ssXXX", Locale.ROOT, OffsetDateTime.class);
```

`parseNumber`는 같은 포맷의 정규형만 허용합니다. 예를 들어 그룹 패턴 `#,##0.00`에서 그룹 구분을 생략하거나 잘못 배치한 문자열은 거부합니다. 임의 일반 십진 문자열은 `Conversions.toBigDecimal`로 읽습니다. 날짜 패턴에서 제거한 정밀도·지역 시간대, float/double 반올림, 마스킹된 문자는 역변환으로 복구할 수 없습니다.
