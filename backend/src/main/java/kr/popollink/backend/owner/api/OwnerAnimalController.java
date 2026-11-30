package kr.popollink.backend.owner.api;

import jakarta.validation.Valid;
import kr.popollink.backend.owner.service.OwnerAnimalService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/owner/animals")
@PreAuthorize("hasRole('OWNER')")
public class OwnerAnimalController {
    private final OwnerAnimalService service;

    public OwnerAnimalController(OwnerAnimalService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OwnerAnimalResponse create(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestPart("animal") OwnerAnimalRequest request,
                                      @RequestPart(value = "image", required = false) MultipartFile image) {
        return service.create(((Number) jwt.getClaim("memberId")).longValue(), request, image);
    }

    @GetMapping
    public Page<OwnerAnimalResponse> mine(@AuthenticationPrincipal Jwt jwt,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return service.findMine(((Number) jwt.getClaim("memberId")).longValue(), pageRequest(page, size));
    }

    @GetMapping("/{id}")
    public OwnerAnimalResponse detail(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.findOne(((Number) jwt.getClaim("memberId")).longValue(), id);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OwnerAnimalResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                      @Valid @RequestPart("animal") OwnerAnimalRequest request,
                                      @RequestPart(value = "image", required = false) MultipartFile image) {
        return service.update(((Number) jwt.getClaim("memberId")).longValue(), id, request, image);
    }

    @PatchMapping("/{id}/status")
    public OwnerAnimalResponse setStatus(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                         @Valid @RequestBody OwnerAnimalStatusRequest request) {
        return service.setStatus(((Number) jwt.getClaim("memberId")).longValue(), id, request.status());
    }

    private static PageRequest pageRequest(int page, int size) {
        if (size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size는 1~100이어야 합니다.");
        return PageRequest.of(Math.max(0, page), size, Sort.by(Sort.Direction.DESC, "updatedAt"));
    }
}
