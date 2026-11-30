package kr.popollink.backend.animal.service;

import kr.popollink.backend.animal.domain.RescueAnimal;
import kr.popollink.backend.animal.persistence.RescueAnimalEntity;
import kr.popollink.backend.animal.persistence.RescueAnimalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnimalSyncService {
    private static final String PUBLIC_API_SOURCE = "NATIONAL_ANIMAL_PROTECTION";

    private final AnimalImportService importService;
    private final RescueAnimalRepository repository;

    public AnimalSyncService(AnimalImportService importService, RescueAnimalRepository repository) {
        this.importService = importService;
        this.repository = repository;
    }

    @Transactional
    public SyncResult syncDogs() {
        AnimalImportService.ImportPreview preview = importService.previewDogs();
        List<RescueAnimal> validAnimals = preview.allAnimals().stream()
                .filter(animal -> animal.sourceId() != null && !animal.sourceId().isBlank())
                .toList();

        if (validAnimals.isEmpty()) {
            return new SyncResult(preview.fetchedCount(), preview.activeCount(), 0, 0,
                    preview.apiTotalCount(), preview.pagesRead());
        }

        Map<String, RescueAnimalEntity> existingBySourceId = repository
                .findAllBySourceAndSourceIdIn(PUBLIC_API_SOURCE,
                        validAnimals.stream().map(RescueAnimal::sourceId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(RescueAnimalEntity::getSourceId, entity -> entity));

        List<RescueAnimalEntity> entities = new ArrayList<>(validAnimals.size());
        int updated = 0;
        int inserted = 0;
        for (RescueAnimal animal : validAnimals) {
            RescueAnimalEntity entity = existingBySourceId.get(animal.sourceId());
            if (entity == null) {
                entities.add(RescueAnimalEntity.from(animal));
                inserted++;
            } else {
                entity.update(animal);
                entities.add(entity);
                updated++;
            }
        }

        repository.saveAll(entities);
        return new SyncResult(preview.fetchedCount(), preview.activeCount(), inserted, updated,
                preview.apiTotalCount(), preview.pagesRead());
    }

    public record SyncResult(int fetchedCount, int activeCount, int insertedCount, int updatedCount,
                             int apiTotalCount, int pagesRead) {}
}
