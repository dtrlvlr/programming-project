package kr.popollink.backend.report.api;

import jakarta.validation.Valid;
import kr.popollink.backend.report.domain.ReportStatus;
import kr.popollink.backend.report.service.ReportService;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {
    private final ReportService service;

    public AdminReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping
    public Page<ReportResponse> queue(@AuthenticationPrincipal Jwt jwt,
                                      @RequestParam(defaultValue = "PENDING") ReportStatus status,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size) {
        if (size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size는 1~100이어야 합니다.");
        return service.queue(status, PageRequest.of(Math.max(0, page), size,
                Sort.by(Sort.Direction.DESC, "createdAt")), ((Number) jwt.getClaim("memberId")).longValue());
    }

    @PatchMapping("/{id}")
    public ReportResponse review(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                 @Valid @RequestBody ReviewReportRequest request) {
        return service.review(id, ((Number) jwt.getClaim("memberId")).longValue(), request);
    }
}
