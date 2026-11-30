package kr.popollink.backend.report.service;

import kr.popollink.backend.animal.persistence.RescueAnimalEntity;
import kr.popollink.backend.animal.persistence.RescueAnimalRepository;
import kr.popollink.backend.member.domain.MemberRole;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.member.persistence.MemberRepository;
import kr.popollink.backend.owner.domain.OwnerAnimalStatus;
import kr.popollink.backend.owner.persistence.OwnerAnimalEntity;
import kr.popollink.backend.owner.persistence.OwnerAnimalRepository;
import kr.popollink.backend.report.api.CreateReportRequest;
import kr.popollink.backend.report.api.ReportResponse;
import kr.popollink.backend.report.api.ReviewReportRequest;
import kr.popollink.backend.report.domain.ReportStatus;
import kr.popollink.backend.report.domain.ReportTargetType;
import kr.popollink.backend.report.persistence.ReportEntity;
import kr.popollink.backend.report.persistence.ReportRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportService {
    private final ReportRepository reportRepository;
    private final MemberRepository memberRepository;
    private final RescueAnimalRepository publicAnimalRepository;
    private final OwnerAnimalRepository ownerAnimalRepository;

    public ReportService(ReportRepository reportRepository, MemberRepository memberRepository,
                         RescueAnimalRepository publicAnimalRepository, OwnerAnimalRepository ownerAnimalRepository) {
        this.reportRepository = reportRepository;
        this.memberRepository = memberRepository;
        this.publicAnimalRepository = publicAnimalRepository;
        this.ownerAnimalRepository = ownerAnimalRepository;
    }

    @Transactional
    public ReportResponse submit(Long reporterId, CreateReportRequest request) {
        MemberEntity reporter = memberRepository.findById(reporterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (reporter.getRole() == MemberRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "관리자 계정은 신고를 제출할 수 없습니다.");
        }

        TargetSnapshot target = findOpenTarget(request.targetType(), request.targetId());
        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
                reporterId, request.targetType(), request.targetId(), ReportStatus.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "같은 개체에 대한 신고가 이미 처리 대기 중입니다.");
        }
        ReportEntity report = reportRepository.save(new ReportEntity(reporter, request.targetType(),
                request.targetId(), target.name(), target.breed(), request.reason(), request.details().trim()));
        return ReportResponse.from(report, reporterId);
    }

    @Transactional(readOnly = true)
    public Page<ReportResponse> mine(Long reporterId, Pageable pageable) {
        return reportRepository.findAllByReporterIdOrderByCreatedAtDesc(reporterId, pageable)
                .map(report -> ReportResponse.from(report, reporterId));
    }

    @Transactional(readOnly = true)
    public Page<ReportResponse> queue(ReportStatus status, Pageable pageable, Long adminId) {
        return reportRepository.findAllByStatusOrderByCreatedAtDesc(status, pageable)
                .map(report -> ReportResponse.from(report, adminId));
    }

    @Transactional
    public ReportResponse review(Long reportId, Long adminId, ReviewReportRequest request) {
        MemberEntity admin = memberRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        ReportEntity report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신고를 찾을 수 없습니다."));
        if (report.getStatus() != ReportStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "대기 중인 신고만 처리할 수 있습니다.");
        }
        if (request.status() != ReportStatus.APPROVED && request.status() != ReportStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "상태는 APPROVED 또는 REJECTED만 지정할 수 있습니다.");
        }

        if (request.status() == ReportStatus.APPROVED) hideReportedTarget(report);
        report.review(request.status(), request.adminNote(), admin);
        return ReportResponse.from(report, adminId);
    }

    private TargetSnapshot findOpenTarget(ReportTargetType type, String targetId) {
        if (type == ReportTargetType.PUBLIC_API_ANIMAL) {
            RescueAnimalEntity animal = publicAnimalRepository.findBySourceIdAndActiveTrue(targetId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신고할 입양 가능 개체를 찾을 수 없습니다."));
            return new TargetSnapshot(animal.getBreed() == null ? "유기동물" : animal.getBreed(), animal.getBreed());
        }
        Long id = parseOwnerAnimalId(targetId);
        OwnerAnimalEntity animal = ownerAnimalRepository.findByIdAndStatus(id, OwnerAnimalStatus.OPEN)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신고할 공개 개체를 찾을 수 없습니다."));
        return new TargetSnapshot(animal.getDisplayName(), animal.getBreed());
    }

    private void hideReportedTarget(ReportEntity report) {
        if (report.getTargetType() == ReportTargetType.PUBLIC_API_ANIMAL) {
            publicAnimalRepository.findFirstBySourceId(report.getTargetId()).ifPresent(RescueAnimalEntity::hideByAdmin);
            return;
        }
        Long id = parseOwnerAnimalId(report.getTargetId());
        ownerAnimalRepository.findById(id).ifPresent(OwnerAnimalEntity::hideByAdmin);
    }

    private static Long parseOwnerAnimalId(String targetId) {
        try {
            return Long.parseLong(targetId);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "견주 개체 ID는 숫자여야 합니다.");
        }
    }

    private record TargetSnapshot(String name, String breed) {}
}
