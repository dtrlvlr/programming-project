package kr.popollink.backend.report.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.popollink.backend.report.domain.ReportStatus;

public record ReviewReportRequest(
        @NotNull ReportStatus status,
        @Size(max = 1000) String adminNote
) {}
