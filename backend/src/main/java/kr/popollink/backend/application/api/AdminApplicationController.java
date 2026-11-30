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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/applications")
@PreAuthorize("hasRole('ADMIN')")
public class AdminApplicationController {
    private final AdoptionApplicationService service;

    public AdminApplicationController(AdoptionApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public Page<AdoptionApplicationResponse> list(@AuthenticationPrincipal Jwt jwt,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return service.findAll(PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)),
                Sort.by(Sort.Direction.DESC, "createdAt")), ((Number) jwt.getClaim("memberId")).longValue());
    }

    @PatchMapping("/{id}/decision")
    public AdoptionApplicationResponse decide(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable Long id,
                                              @Valid @RequestBody DecisionRequest request) {
        return service.decide(id, request.status(), request.adminNote(), request.meetingAt(),
                ((Number) jwt.getClaim("memberId")).longValue());
    }
}
