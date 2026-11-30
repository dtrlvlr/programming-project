package kr.popollink.backend.application.api;

import jakarta.validation.Valid;
import kr.popollink.backend.application.service.AdoptionApplicationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
@PreAuthorize("hasRole('ADOPTER')")
public class AdoptionApplicationController {
    private final AdoptionApplicationService service;

    public AdoptionApplicationController(AdoptionApplicationService service) {
        this.service = service;
    }

    @PostMapping
    public AdoptionApplicationResponse create(@AuthenticationPrincipal Jwt jwt,
                                              @Valid @RequestBody CreateApplicationRequest request) {
        return service.create(((Number) jwt.getClaim("memberId")).longValue(), request);
    }

    @GetMapping("/mine")
    public Page<AdoptionApplicationResponse> mine(@AuthenticationPrincipal Jwt jwt,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return service.findMine(((Number) jwt.getClaim("memberId")).longValue(), pageRequest(page, size));
    }

    @PatchMapping("/{id}/withdraw")
    public AdoptionApplicationResponse withdraw(@AuthenticationPrincipal Jwt jwt,
                                                @PathVariable Long id) {
        return service.withdraw(((Number) jwt.getClaim("memberId")).longValue(), id);
    }

    private static PageRequest pageRequest(int page, int size) {
        return PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)),
                Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
