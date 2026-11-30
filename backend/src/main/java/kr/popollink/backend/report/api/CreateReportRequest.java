package kr.popollink.backend.report.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.popollink.backend.report.domain.ReportReason;
import kr.popollink.backend.report.domain.ReportTargetType;

public record CreateReportRequest(
        @NotNull ReportTargetType targetType,
        @NotBlank @Size(max = 80) String targetId,
        @NotNull ReportReason reason,
        @NotBlank @Size(min = 10, max = 2000) String details
) {}
