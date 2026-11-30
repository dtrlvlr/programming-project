package kr.popollink.backend.owner.api;

import kr.popollink.backend.animal.domain.ActivityLevel;
import kr.popollink.backend.owner.domain.OwnerAnimalStatus;
import kr.popollink.backend.owner.persistence.OwnerAnimalEntity;

import java.time.OffsetDateTime;
import java.util.List;

public record OwnerAnimalResponse(Long id, String displayName, String breed, String ageText,
                                  Double weightKg, String sex, String neutered,
                                  ActivityLevel activityLevel, String description, String imageUrl,
                                  List<String> tags, OwnerAnimalStatus status,
                                  boolean requiresYard, Double maxAloneHours,
                                  Boolean compatibleWithDogs, Boolean compatibleWithCats,
                                  boolean beginnerFriendly, Double monthlyCost,
                                  OffsetDateTime createdAt, OffsetDateTime updatedAt) {
    public static OwnerAnimalResponse from(OwnerAnimalEntity animal) {
        return new OwnerAnimalResponse(animal.getId(), animal.getDisplayName(), animal.getBreed(),
                animal.getAgeText(), animal.getWeightKg(), animal.getSex(), animal.getNeutered(),
                animal.getActivityLevel(), animal.getDescription(), animal.getImageUrl(),
                animal.getTags(), animal.getStatus(), animal.isRequiresYard(), animal.getMaxAloneHours(),
                animal.getCompatibleWithDogs(), animal.getCompatibleWithCats(), animal.isBeginnerFriendly(),
                animal.getMonthlyCost(), animal.getCreatedAt(), animal.getUpdatedAt());
    }
}
