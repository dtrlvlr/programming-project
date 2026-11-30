package kr.popollink.backend.report.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.report.domain.ReportReason;
import kr.popollink.backend.report.domain.ReportStatus;
import kr.popollink.backend.report.domain.ReportTargetType;

import java.time.OffsetDateTime;

@Entity
@Table(name = "animal_reports")
public class ReportEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    private MemberEntity reporter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReportTargetType targetType;

    @Column(nullable = false, length = 80)
    private String targetId;

    @Column(nullable = false, length = 200)
    private String targetNameSnapshot;

    @Column(length = 200)
    private String targetBreedSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ReportReason reason;

    @Column(nullable = false, length = 2000)
    private String details;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status;

    @Column(length = 1000)
    private String adminNote;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    private OffsetDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private MemberEntity reviewedBy;

    protected ReportEntity() {}

    public ReportEntity(MemberEntity reporter, ReportTargetType targetType, String targetId,
                        String targetNameSnapshot, String targetBreedSnapshot,
                        ReportReason reason, String details) {
        this.reporter = reporter;
        this.targetType = targetType;
        this.targetId = targetId;
        this.targetNameSnapshot = targetNameSnapshot;
        this.targetBreedSnapshot = targetBreedSnapshot;
        this.reason = reason;
        this.details = details;
        this.status = ReportStatus.PENDING;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
    }

    public void review(ReportStatus status, String adminNote, MemberEntity admin) {
        if (this.status != ReportStatus.PENDING) {
            throw new IllegalStateException("대기 중인 신고만 처리할 수 있습니다.");
        }
        if (status != ReportStatus.APPROVED && status != ReportStatus.REJECTED) {
            throw new IllegalArgumentException("승인 또는 반려만 선택할 수 있습니다.");
        }
        this.status = status;
        this.adminNote = adminNote;
        this.reviewedBy = admin;
        this.reviewedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public MemberEntity getReporter() { return reporter; }
    public ReportTargetType getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getTargetNameSnapshot() { return targetNameSnapshot; }
    public String getTargetBreedSnapshot() { return targetBreedSnapshot; }
    public ReportReason getReason() { return reason; }
    public String getDetails() { return details; }
    public ReportStatus getStatus() { return status; }
    public String getAdminNote() { return adminNote; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
}
