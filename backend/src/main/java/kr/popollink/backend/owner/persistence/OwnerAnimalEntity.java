package kr.popollink.backend.owner.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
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
import kr.popollink.backend.animal.domain.ActivityLevel;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.owner.domain.OwnerAnimalStatus;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "owner_animals")
public class OwnerAnimalEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private MemberEntity owner;

    @Column(nullable = false, length = 100)
    private String displayName;
    @Column(nullable = false, length = 200)
    private String breed;
    @Column(length = 80)
    private String ageText;
    private Double weightKg;
    @Column(length = 30)
    private String sex;
    @Column(length = 30)
    private String neutered;
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ActivityLevel activityLevel;
    @Column(length = 2000)
    private String description;
    @Column(length = 1000)
    private String imageUrl;
    private boolean requiresYard;
    private Double maxAloneHours;
    private Boolean compatibleWithDogs;
    private Boolean compatibleWithCats;
    private boolean beginnerFriendly;
    private Double monthlyCost;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "owner_animal_tags", joinColumns = @JoinColumn(name = "animal_id"))
    @Column(name = "tag", nullable = false, length = 80)
    private List<String> tags = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OwnerAnimalStatus status;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean hiddenByAdmin;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    protected OwnerAnimalEntity() {}

    public OwnerAnimalEntity(MemberEntity owner, String displayName, String breed, String ageText,
                             Double weightKg, String sex, String neutered, ActivityLevel activityLevel,
                             String description, String imageUrl, List<String> tags,
                             boolean requiresYard, Double maxAloneHours, Boolean compatibleWithDogs,
                             Boolean compatibleWithCats, boolean beginnerFriendly, Double monthlyCost) {
        this.owner = owner;
        update(displayName, breed, ageText, weightKg, sex, neutered, activityLevel, description, imageUrl, tags,
                requiresYard, maxAloneHours, compatibleWithDogs, compatibleWithCats, beginnerFriendly, monthlyCost);
        this.status = OwnerAnimalStatus.OPEN;
    }

    public void update(String displayName, String breed, String ageText, Double weightKg,
                       String sex, String neutered, ActivityLevel activityLevel,
                       String description, String imageUrl, List<String> tags,
                       boolean requiresYard, Double maxAloneHours, Boolean compatibleWithDogs,
                       Boolean compatibleWithCats, boolean beginnerFriendly, Double monthlyCost) {
        this.displayName = displayName.trim();
        this.breed = breed.trim();
        this.ageText = ageText;
        this.weightKg = weightKg;
        this.sex = sex;
        this.neutered = neutered;
        this.activityLevel = activityLevel;
        this.description = description;
        this.requiresYard = requiresYard;
        this.maxAloneHours = maxAloneHours;
        this.compatibleWithDogs = compatibleWithDogs;
        this.compatibleWithCats = compatibleWithCats;
        this.beginnerFriendly = beginnerFriendly;
        this.monthlyCost = monthlyCost;
        if (imageUrl != null) this.imageUrl = imageUrl;
        this.tags.clear();
        if (tags != null) this.tags.addAll(tags);
    }

    public void setStatus(OwnerAnimalStatus status) {
        if (hiddenByAdmin && status == OwnerAnimalStatus.OPEN) {
            throw new IllegalStateException("관리자 검토로 비공개 처리된 개체는 다시 공개할 수 없습니다.");
        }
        this.status = status;
    }

    public void hideByAdmin() {
        this.hiddenByAdmin = true;
        this.status = OwnerAnimalStatus.CLOSED;
    }

    public void restoreByAdmin() {
        this.hiddenByAdmin = false;
        this.status = OwnerAnimalStatus.OPEN;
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
    public String getDisplayName() { return displayName; }
    public String getBreed() { return breed; }
    public String getAgeText() { return ageText; }
    public Double getWeightKg() { return weightKg; }
    public String getSex() { return sex; }
    public String getNeutered() { return neutered; }
    public ActivityLevel getActivityLevel() { return activityLevel; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public List<String> getTags() { return List.copyOf(tags); }
    public OwnerAnimalStatus getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public boolean isRequiresYard() { return requiresYard; }
    public Double getMaxAloneHours() { return maxAloneHours; }
    public Boolean getCompatibleWithDogs() { return compatibleWithDogs; }
    public Boolean getCompatibleWithCats() { return compatibleWithCats; }
    public boolean isBeginnerFriendly() { return beginnerFriendly; }
    public Double getMonthlyCost() { return monthlyCost; }
}
