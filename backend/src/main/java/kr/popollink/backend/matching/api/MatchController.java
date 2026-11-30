package kr.popollink.backend.matching.api;

import jakarta.validation.Valid;
import kr.popollink.backend.matching.service.MatchService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static kr.popollink.backend.matching.api.MatchModels.*;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchService service;
    public MatchController(MatchService service) { this.service = service; }

    @PostMapping("/adoption")
    @PreAuthorize("hasRole('ADOPTER')")
    public MatchResponse adoption(@Valid @RequestBody AdoptionMatchRequest request) {
        return new MatchResponse(service.matchAdoption(request));
    }

    @PostMapping("/rehoming")
    @PreAuthorize("hasRole('OWNER')")
    public MatchResponse rehoming(@Valid @RequestBody RehomingMatchRequest request) {
        return new MatchResponse(service.matchRehoming(request));
    }
}
