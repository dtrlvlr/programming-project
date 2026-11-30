package kr.popollink.backend.owner.persistence;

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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.owner.domain.RehomingReviewStatus;

import java.time.OffsetDateTime;

@Entity
@Table(name = "rehoming_review_requests")
public class RehomingReviewRequestEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private MemberEntity owner;

    @Column(nullable = false, length = 100)
    private String petName;
    @Column(nullable = false, length = 200)
    private String breed;
    @Column(nullable = false, columnDefinition = "text")
    private String petJson;
    @Column(nullable = false, columnDefinition = "text")
    private String matchesJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RehomingReviewStatus status = RehomingReviewStatus.PENDING;

    @Column(length = 1000)
    private String adminNote;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private MemberEntity reviewedBy;
    private OffsetDateTime reviewedAt;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    protected RehomingReviewRequestEntity() {}

    public RehomingReviewRequestEntity(MemberEntity owner, String petName, String breed,
                                       String petJson, String matchesJson) {
        this.owner = owner;
        this.petName = petName;
        this.breed = breed;
        this.petJson = petJson;
        this.matchesJson = matchesJson;
    }

    public void review(RehomingReviewStatus status, String note, MemberEntity admin) {
        if (this.status != RehomingReviewStatus.PENDING) {
            throw new IllegalStateException("대기 중인 역방향 매칭 요청만 처리할 수 있습니다.");
        }
        if (status == RehomingReviewStatus.PENDING) {
            throw new IllegalArgumentException("검토 완료 또는 반려만 선택할 수 있습니다.");
        }
        this.status = status;
        this.adminNote = note;
        this.reviewedBy = admin;
        this.reviewedAt = OffsetDateTime.now();
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() { updatedAt = OffsetDateTime.now(); }

    public Long getId() { return id; }
    public MemberEntity getOwner() { return owner; }
    public String getPetName() { return petName; }
    public String getBreed() { return breed; }
    public String getPetJson() { return petJson; }
    public String getMatchesJson() { return matchesJson; }
    public RehomingReviewStatus getStatus() { return status; }
    public String getAdminNote() { return adminNote; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
}
