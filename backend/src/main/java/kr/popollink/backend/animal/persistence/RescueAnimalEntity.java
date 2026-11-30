package kr.popollink.backend.animal.persistence;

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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import kr.popollink.backend.animal.domain.ActivityLevel;
import kr.popollink.backend.animal.domain.RescueAnimal;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rescue_animals", uniqueConstraints =
        @UniqueConstraint(name = "uk_rescue_animal_source_id", columnNames = {"source", "source_id"}))
public class RescueAnimalEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String source;

    @Column(name = "source_id", nullable = false, length = 80)
    private String sourceId;

    @Column(length = 80)
    private String noticeNumber;
    @Column(length = 80)
    private String speciesCode;
    @Column(length = 300)
    private String breed;
    @Column(length = 200)
    private String color;
    @Column(length = 80)
    private String ageText;
    private Double weightKg;
    private LocalDate rescuedAt;
    @Column(length = 500)
    private String rescuedPlace;
    @Column(length = 30)
    private String sex;
    @Column(length = 30)
    private String neutered;
    @Column(length = 100)
    private String processStatus;
    private LocalDate noticeEndsAt;
    @Column(length = 200)
    private String shelterName;
    @Column(length = 500)
    private String shelterAddress;
    @Column(length = 50)
    private String shelterPhone;
    @Column(length = 1000)
    private String imageUrl;
    @Column(length = 2000)
    private String description;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean active;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean apiActive;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean hiddenByAdmin;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ActivityLevel activityLevel;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "rescue_animal_tags", joinColumns = @JoinColumn(name = "animal_id"))
    @Column(name = "tag", nullable = false, length = 80)
    private List<String> tags = new ArrayList<>();

    private OffsetDateTime syncedAt;

    protected RescueAnimalEntity() {}

    public static RescueAnimalEntity from(RescueAnimal animal) {
        RescueAnimalEntity entity = new RescueAnimalEntity();
        entity.update(animal);
        return entity;
    }

    public void update(RescueAnimal animal) {
        this.source = animal.source();
        this.sourceId = animal.sourceId();
        this.noticeNumber = animal.noticeNumber();
        this.speciesCode = animal.speciesCode();
        this.breed = animal.breed();
        this.color = animal.color();
        this.ageText = animal.ageText();
        this.weightKg = animal.weightKg();
        this.rescuedAt = animal.rescuedAt();
        this.rescuedPlace = animal.rescuedPlace();
        this.sex = animal.sex();
        this.neutered = animal.neutered();
        this.processStatus = animal.processStatus();
        this.noticeEndsAt = animal.noticeEndsAt();
        this.shelterName = animal.shelterName();
        this.shelterAddress = animal.shelterAddress();
        this.shelterPhone = animal.shelterPhone();
        this.imageUrl = animal.imageUrl();
        this.description = animal.description();
        this.apiActive = animal.active();
        this.active = this.apiActive && !this.hiddenByAdmin;
        this.activityLevel = animal.activityLevel();
        this.tags.clear();
        this.tags.addAll(animal.tags());
        this.syncedAt = animal.syncedAt();
    }

    public RescueAnimal toModel() {
        return new RescueAnimal(source, sourceId, noticeNumber, speciesCode, breed, color, ageText,
                weightKg, rescuedAt, rescuedPlace, sex, neutered, processStatus, noticeEndsAt,
                shelterName, shelterAddress, shelterPhone, imageUrl, description, activityLevel,
                List.copyOf(tags), active, syncedAt);
    }

    public String getSourceId() {
        return sourceId;
    }

    public Long getId() { return id; }
    public String getBreed() { return breed; }
    public String getImageUrl() { return imageUrl; }
    public boolean isActive() { return active; }

    public void hideByAdmin() {
        this.hiddenByAdmin = true;
        this.active = false;
    }

    public void restoreByAdmin() {
        this.hiddenByAdmin = false;
        this.active = this.apiActive;
    }
}
