package kr.popollink.backend.owner.api;

import jakarta.validation.Valid;
import kr.popollink.backend.owner.service.RehomingReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner/rehoming-requests")
@PreAuthorize("hasRole('OWNER')")
public class OwnerRehomingReviewController {
    private final RehomingReviewService service;

    public OwnerRehomingReviewController(RehomingReviewService service) {
        this.service = service;
    }

    @PostMapping
    public RehomingReviewResponse submit(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody CreateRehomingReviewRequest request) {
        return service.submit(((Number) jwt.getClaim("memberId")).longValue(), request);
    }

    @GetMapping
    public Page<RehomingReviewResponse> mine(@AuthenticationPrincipal Jwt jwt,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return service.mine(((Number) jwt.getClaim("memberId")).longValue(),
                PageRequest.of(Math.max(0, page), Math.max(1, Math.min(size, 100)),
                        Sort.by(Sort.Direction.DESC, "createdAt")));
    }
}
