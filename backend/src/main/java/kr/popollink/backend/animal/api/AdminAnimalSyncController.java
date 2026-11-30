package kr.popollink.backend.animal.api;

import kr.popollink.backend.animal.service.AnimalSyncService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/animals")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnimalSyncController {
    private final AnimalSyncService syncService;

    public AdminAnimalSyncController(AnimalSyncService syncService) {
        this.syncService = syncService;
    }

    @PostMapping("/sync")
    public AnimalSyncService.SyncResult sync() {
        return syncService.syncDogs();
    }
}
