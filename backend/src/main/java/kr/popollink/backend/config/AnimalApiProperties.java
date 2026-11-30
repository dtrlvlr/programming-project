package kr.popollink.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "animal-api")
public record AnimalApiProperties(String baseUrl, String serviceKey, int rowsPerPage, int maxPages,
                                  boolean previewOnStart, boolean syncOnStart) {
    public AnimalApiProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://apis.data.go.kr/1543061/abandonmentPublicService_v2";
        }
        if (rowsPerPage < 1 || rowsPerPage > 1000) {
            rowsPerPage = 1000;
        }
        if (maxPages < 1) {
            maxPages = 20;
        }
    }
}
