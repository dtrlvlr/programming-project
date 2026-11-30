package kr.popollink.backend.animal.api;

import jakarta.validation.Valid;
import kr.popollink.backend.animal.persistence.RescueAnimalRepository;
import kr.popollink.backend.owner.persistence.OwnerAnimalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnimalModerationController {
    private final RescueAnimalRepository publicAnimals;
    private final OwnerAnimalRepository ownerAnimals;

    public AdminAnimalModerationController(RescueAnimalRepository publicAnimals,
                                           OwnerAnimalRepository ownerAnimals) {
        this.publicAnimals = publicAnimals;
        this.ownerAnimals = ownerAnimals;
    }

    @PatchMapping("/animals/{sourceId}/visibility")
    public void setPublicAnimalVisibility(@PathVariable String sourceId,
                                          @Valid @RequestBody VisibilityRequest request) {
        var animal = publicAnimals.findFirstBySourceId(sourceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "개체를 찾을 수 없습니다."));
        if (request.visible()) animal.restoreByAdmin();
        else animal.hideByAdmin();
        publicAnimals.save(animal);
    }

    @PatchMapping("/owner-animals/{id}/visibility")
    public void setOwnerAnimalVisibility(@PathVariable Long id,
                                         @Valid @RequestBody VisibilityRequest request) {
        var animal = ownerAnimals.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "개체를 찾을 수 없습니다."));
        if (request.visible()) animal.restoreByAdmin();
        else animal.hideByAdmin();
        ownerAnimals.save(animal);
    }
}
