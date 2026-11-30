package kr.popollink.backend.owner.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import kr.popollink.backend.animal.domain.ActivityLevel;

import java.util.List;

public record OwnerAnimalRequest(
        @NotBlank @Size(max = 100) String displayName,
        @NotBlank @Size(max = 200) String breed,
        @Size(max = 80) String ageText,
        @DecimalMin("0.0") Double weightKg,
        @Size(max = 30) String sex,
        @Size(max = 30) String neutered,
        ActivityLevel activityLevel,
        @Size(max = 2000) String description,
        @Size(max = 12) List<@NotBlank @Size(max = 80) String> tags,
        boolean requiresYard,
        @DecimalMin("0.0") Double maxAloneHours,
        Boolean compatibleWithDogs,
        Boolean compatibleWithCats,
        boolean beginnerFriendly,
        @DecimalMin("0.0") Double monthlyCost
) {}
