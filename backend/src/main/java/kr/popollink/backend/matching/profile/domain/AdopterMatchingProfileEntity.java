package kr.popollink.backend.matching.profile.domain;

import jakarta.persistence.*;
import kr.popollink.backend.animal.domain.ActivityLevel;
import kr.popollink.backend.member.persistence.MemberEntity;
import java.time.OffsetDateTime;

@Entity
@Table(name = "adopter_matching_profiles", uniqueConstraints =
    @UniqueConstraint(name = "uk_adopter_matching_profile_member", columnNames = "member_id"))
public class AdopterMatchingProfileEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberEntity member;

    @Column(nullable = false, length = 20)
    private String homeType;
    @Column(nullable = false)
    private boolean hasYard;
    @Column(nullable = false)
    private double dailyAbsenceHours;
    @Column(nullable = false)
    private boolean hasOtherPets;
    @Column(nullable = false)
    private boolean otherPetsAreDogs;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActivityLevel preferredActivity;
    @Column(nullable = false)
    private int experienceLevel;
    @Column(nullable = false)
    private double monthlyBudget;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean availableForRehoming;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    protected AdopterMatchingProfileEntity() {}

    public AdopterMatchingProfileEntity(MemberEntity member, String homeType, boolean hasYard,
            double dailyAbsenceHours, boolean hasOtherPets, boolean otherPetsAreDogs,
            ActivityLevel preferredActivity, int experienceLevel, double monthlyBudget,
            boolean availableForRehoming) {
        this.member = member;
        update(homeType, hasYard, dailyAbsenceHours, hasOtherPets, otherPetsAreDogs,
                preferredActivity, experienceLevel, monthlyBudget, availableForRehoming);
    }

    public void update(String homeType, boolean hasYard, double dailyAbsenceHours,
            boolean hasOtherPets, boolean otherPetsAreDogs, ActivityLevel preferredActivity,
            int experienceLevel, double monthlyBudget, boolean availableForRehoming) {
        this.homeType = homeType;
        this.hasYard = hasYard;
        this.dailyAbsenceHours = dailyAbsenceHours;
        this.hasOtherPets = hasOtherPets;
        this.otherPetsAreDogs = otherPetsAreDogs;
        this.preferredActivity = preferredActivity;
        this.experienceLevel = experienceLevel;
        this.monthlyBudget = monthlyBudget;
        this.availableForRehoming = availableForRehoming;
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
    public MemberEntity getMember() { return member; }
    public String getHomeType() { return homeType; }
    public boolean isHasYard() { return hasYard; }
    public double getDailyAbsenceHours() { return dailyAbsenceHours; }
    public boolean isHasOtherPets() { return hasOtherPets; }
    public boolean isOtherPetsAreDogs() { return otherPetsAreDogs; }
    public ActivityLevel getPreferredActivity() { return preferredActivity; }
    public int getExperienceLevel() { return experienceLevel; }
    public double getMonthlyBudget() { return monthlyBudget; }
    public boolean isAvailableForRehoming() { return availableForRehoming; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}

