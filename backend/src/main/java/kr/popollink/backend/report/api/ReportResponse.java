package kr.popollink.backend.report.api;

import kr.popollink.backend.report.domain.ReportStatus;
import kr.popollink.backend.report.domain.ReportTargetType;
import kr.popollink.backend.report.persistence.ReportEntity;

import java.time.OffsetDateTime;

public record ReportResponse(Long id, ReportTargetType targetType, String targetId,
                             String targetName, String targetBreed, String reason, String details,
                             ReportStatus status, String reporterName, String reporterEmail,
                             String adminNote, OffsetDateTime createdAt, OffsetDateTime reviewedAt) {
    public static ReportResponse from(ReportEntity report, Long viewerId) {
        boolean reporterViewing = report.getReporter().getId().equals(viewerId);
        String name = reporterViewing ? report.getReporter().getName() : maskName(report.getReporter().getName());
        String email = reporterViewing ? report.getReporter().getEmail() : maskEmail(report.getReporter().getEmail());
        return new ReportResponse(report.getId(), report.getTargetType(), report.getTargetId(),
                report.getTargetNameSnapshot(), report.getTargetBreedSnapshot(), report.getReason().name(),
                report.getDetails(), report.getStatus(), name, email, report.getAdminNote(),
                report.getCreatedAt(), report.getReviewedAt());
    }

    private static String maskName(String name) {
        if (name == null || name.isBlank()) return "*";
        if (name.length() == 1) return "*";
        if (name.length() == 2) return name.charAt(0) + "*";
        return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
    }

    private static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0) return "***";
        String local = email.substring(0, at);
        return (local.length() == 1 ? local : local.substring(0, Math.min(2, local.length())) + "***")
                + email.substring(at);
    }
}
