package kr.popollink.backend.application.persistence;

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
import kr.popollink.backend.animal.persistence.RescueAnimalEntity;
import kr.popollink.backend.application.domain.ApplicationStatus;
import kr.popollink.backend.member.persistence.MemberEntity;

import java.time.OffsetDateTime;

@Entity
@Table(name = "adoption_applications")
public class AdoptionApplicationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id", nullable = false)
    private MemberEntity applicant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private RescueAnimalEntity animal;

    @Column(nullable = false, length = 30)
    private String phoneNumber;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(length = 1000)
    private String adminNote;
    private OffsetDateTime meetingAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    protected AdoptionApplicationEntity() {}

    public AdoptionApplicationEntity(MemberEntity applicant, RescueAnimalEntity animal,
                                     String phoneNumber, String message) {
        this.applicant = applicant;
        this.animal = animal;
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.status = ApplicationStatus.PENDING;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public void decide(ApplicationStatus decision, String note, OffsetDateTime scheduledAt) {
        if (status == ApplicationStatus.REJECTED || status == ApplicationStatus.WITHDRAWN || status == ApplicationStatus.COMPLETED) {
            throw new IllegalStateException("종료된 신청은 다시 변경할 수 없습니다.");
        }
        if (decision == ApplicationStatus.PENDING || decision == ApplicationStatus.WITHDRAWN) {
            throw new IllegalArgumentException("관리자가 설정할 수 없는 상태입니다.");
        }
        if (decision == ApplicationStatus.MEETING_SCHEDULED && scheduledAt == null) {
            throw new IllegalArgumentException("상담 일시를 입력해 주세요.");
        }
        status = decision;
        adminNote = note == null || note.isBlank() ? null : note.trim();
        meetingAt = decision == ApplicationStatus.MEETING_SCHEDULED ? scheduledAt : null;
    }

    public void withdraw(Long memberId) {
        if (!applicant.getId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 신청만 철회할 수 있습니다.");
        }
        if (status != ApplicationStatus.PENDING) {
            throw new IllegalStateException("대기 중인 신청만 철회할 수 있습니다.");
        }
        status = ApplicationStatus.WITHDRAWN;
    }

    public Long getId() { return id; }
    public MemberEntity getApplicant() { return applicant; }
    public RescueAnimalEntity getAnimal() { return animal; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getMessage() { return message; }
    public ApplicationStatus getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public String getAdminNote() { return adminNote; }
    public OffsetDateTime getMeetingAt() { return meetingAt; }
}
