package kr.popollink.backend.report.persistence;

import kr.popollink.backend.report.domain.ReportStatus;
import kr.popollink.backend.report.domain.ReportTargetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<ReportEntity, Long> {
    Page<ReportEntity> findAllByReporterIdOrderByCreatedAtDesc(Long reporterId, Pageable pageable);
    Page<ReportEntity> findAllByStatusOrderByCreatedAtDesc(ReportStatus status, Pageable pageable);
    boolean existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
            Long reporterId, ReportTargetType targetType, String targetId, ReportStatus status);
}
