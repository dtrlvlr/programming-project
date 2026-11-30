package kr.popollink.backend.animal.service;

import kr.popollink.backend.animal.api.AnimalPublicApiClient;
import kr.popollink.backend.animal.domain.RescueAnimal;
import kr.popollink.backend.config.AnimalApiProperties;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** API 수집 → 공통 스키마 변환 → 종료/만료 공고 제외 */
@Service
public class AnimalImportService {
    private final AnimalPublicApiClient apiClient;
    private final AnimalDataCleaner cleaner;
    private final AnimalApiProperties properties;

    public AnimalImportService(AnimalPublicApiClient apiClient,
                               AnimalDataCleaner cleaner,
                               AnimalApiProperties properties) {
        this.apiClient = apiClient;
        this.cleaner = cleaner;
        this.properties = properties;
    }

    public ImportPreview previewDogs() {
        List<RescueAnimal> activeAnimals = new ArrayList<>();
        List<RescueAnimal> allAnimals = new ArrayList<>();
        int fetched = 0;
        int totalCount = 0;
        int pageNumber = 1;

        do {
            AnimalPublicApiClient.Page page = apiClient.fetchDogs(pageNumber);
            totalCount = page.totalCount();
            fetched += page.records().size();
            page.records().stream().map(cleaner::clean).forEach(animal -> {
                allAnimals.add(animal);
                if (cleaner.isActive(animal)) activeAnimals.add(animal);
            });

            if (page.records().isEmpty()) break;
            pageNumber++;
        } while ((long) (pageNumber - 1) * properties.rowsPerPage() < totalCount
                && pageNumber <= properties.maxPages());

        return new ImportPreview(fetched, activeAnimals.size(), totalCount,
                pageNumber - 1, activeAnimals, allAnimals);
    }

    public record ImportPreview(int fetchedCount, int activeCount, int apiTotalCount,
                                int pagesRead, List<RescueAnimal> animals,
                                List<RescueAnimal> allAnimals) {}
}
