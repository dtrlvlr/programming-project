package kr.popollink.backend.matching.profile.api;

import jakarta.validation.Valid;
import kr.popollink.backend.matching.profile.service.AdopterMatchingProfileService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/adopter-profile/me")
@PreAuthorize("hasRole('ADOPTER')")
public class AdopterProfileController {
    private final AdopterMatchingProfileService service;
    public AdopterProfileController(AdopterMatchingProfileService service) { this.service = service; }

    @GetMapping
    public AdopterProfileResponse mine(@AuthenticationPrincipal Jwt jwt) {
        return service.findMine(memberId(jwt));
    }

    @PutMapping
    public AdopterProfileResponse save(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody AdopterProfileRequest request) {
        return service.save(memberId(jwt), request);
    }

    private static Long memberId(Jwt jwt) { return ((Number) jwt.getClaim("memberId")).longValue(); }
}
