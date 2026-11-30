package kr.popollink.backend.animal.api;

import com.fasterxml.jackson.databind.JsonNode;
import kr.popollink.backend.config.AnimalApiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

/** 공공데이터포털 국가동물보호정보시스템 구조동물 조회 API 연결부 */
@Component
public class AnimalPublicApiClient {
    private static final Logger log = LoggerFactory.getLogger(AnimalPublicApiClient.class);
    private static final String ENDPOINT = "/abandonmentPublic_v2";

    private final RestClient restClient;
    private final AnimalApiProperties properties;

    public AnimalPublicApiClient(RestClient.Builder builder,
                                 AnimalApiProperties properties) {
        this.restClient = builder.baseUrl(properties.baseUrl()).build();
        this.properties = properties;
    }

    public Page fetchDogs(int pageNumber) {
        if (properties.serviceKey() == null || properties.serviceKey().isBlank()) {
            throw new IllegalStateException("ANIMAL_API_SERVICE_KEY 환경 변수에 공공데이터포털 인증키를 설정해 주세요.");
        }

        JsonNode root = restClient.get()
                .uri(builder -> builder.path(ENDPOINT)
                        // 인증키는 URL 인코딩 전의 일반 문자열로 설정합니다.
                        .queryParam("serviceKey", properties.serviceKey())
                        .queryParam("upkind", "417000")
                        .queryParam("pageNo", pageNumber)
                        .queryParam("numOfRows", properties.rowsPerPage())
                        .queryParam("_type", "json")
                        .build())
                .retrieve()
                .body(JsonNode.class);

        JsonNode response = root == null ? null : root.path("response");
        if (response == null || response.isMissingNode()) {
            throw new IllegalStateException("공공 API 응답에 response 항목이 없습니다.");
        }

        JsonNode header = response.path("header");
        String resultCode = header.path("resultCode").asText("");
        if (!"00".equals(resultCode)) {
            String message = header.path("resultMsg").asText("알 수 없는 API 오류");
            throw new IllegalStateException("공공 API 오류 (" + resultCode + "): " + message);
        }

        JsonNode body = response.path("body");
        int totalCount = body.path("totalCount").asInt(0);
        JsonNode items = body.path("items").path("item");
        List<JsonNode> records = new ArrayList<>();
        if (items.isArray()) {
            items.forEach(records::add);
        } else if (items.isObject()) {
            records.add(items);
        }
        if (pageNumber == 1 && !records.isEmpty()) {
            List<String> fieldNames = new ArrayList<>();
            records.get(0).fieldNames().forEachRemaining(fieldNames::add);
            log.info("공공 API 첫 개체 필드명(값 제외): {}", fieldNames);
        }
        return new Page(totalCount, records);
    }

    public record Page(int totalCount, List<JsonNode> records) {}
}
