package kr.popollink.backend.animal.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "animal-api", name = "scheduled-sync-enabled", havingValue = "true")
public class AnimalSyncScheduler {
    private static final Logger log = LoggerFactory.getLogger(AnimalSyncScheduler.class);
    private final AnimalSyncService syncService;

    public AnimalSyncScheduler(AnimalSyncService syncService) {
        this.syncService = syncService;
    }

    @Scheduled(fixedDelayString = "${animal-api.sync-interval-ms:86400000}", initialDelay = 60000)
    public void syncOnSchedule() {
        try {
            AnimalSyncService.SyncResult result = syncService.syncDogs();
            log.info("정기 공공 API 동기화 완료: 신규 {}건, 갱신 {}건, 사용 가능 {}건",
                    result.insertedCount(), result.updatedCount(), result.activeCount());
        } catch (Exception exception) {
            log.error("정기 공공 API 동기화에 실패했습니다.", exception);
        }
    }
}
