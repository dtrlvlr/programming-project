package kr.popollink.backend.animal.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import kr.popollink.backend.config.AnimalApiProperties;

@Component
public class AnimalImportPreviewRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AnimalImportPreviewRunner.class);
    private final AnimalImportService importService;
    private final AnimalSyncService syncService;
    private final AnimalApiProperties properties;

    public AnimalImportPreviewRunner(AnimalImportService importService,
                                     AnimalSyncService syncService,
                                     AnimalApiProperties properties) {
        this.importService = importService;
        this.syncService = syncService;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (properties.syncOnStart()) {
            AnimalSyncService.SyncResult result = syncService.syncDogs();
            log.info("공공 API 동기화 완료: 신규 {}건, 갱신 {}건, 사용 가능 {}건, {}페이지 확인 (API 전체 {}건)",
                    result.insertedCount(), result.updatedCount(), result.activeCount(),
                    result.pagesRead(), result.apiTotalCount());
            return;
        }
        if (!properties.previewOnStart()) return;

        AnimalImportService.ImportPreview preview = importService.previewDogs();
        log.info("공공 API 수집 미리보기 완료: 전체 응답 {}건 중 사용 가능 {}건, {}페이지 확인 (API 전체 {}건)",
                preview.fetchedCount(), preview.activeCount(), preview.pagesRead(), preview.apiTotalCount());
        preview.animals().stream().limit(5).forEach(animal ->
                log.info("개체 미리보기: 원본번호={}, 품종={}, 활동량={}, 태그={}",
                        animal.sourceId(), animal.breed(), animal.activityLevel(), animal.tags()));
    }
}
