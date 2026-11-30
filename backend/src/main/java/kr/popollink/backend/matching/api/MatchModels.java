package kr.popollink.backend.matching.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public final class MatchModels {
    private MatchModels() {}

    public record AdopterProfile(
        @NotBlank String id, @NotBlank String name,
        @NotBlank String homeType, boolean hasYard,
        @DecimalMin("0.0") @DecimalMax("24.0") double dailyAbsenceHours,
        boolean hasOtherPets, boolean otherPetsAreDogs,
        @NotBlank String preferredActivity,
        @Min(0) @Max(2) int experienceLevel,
        @DecimalMin("0.0") double monthlyBudget
    ) {}

    public record PetProfile(
        @NotBlank String id, @NotBlank String name,
        String breed, @NotBlank String size, @NotBlank String activity,
        boolean requiresYard,
        @DecimalMin("0.0") @DecimalMax("24.0") double maxAloneHours,
        Boolean compatibleWithDogs, Boolean compatibleWithCats,
        boolean beginnerFriendly,
        @DecimalMin("0.0") double monthlyCost,
        String temperament, String healthNotes
    ) {}

    public record AdoptionMatchRequest(
        @NotNull @Valid AdopterProfile adopter,
        @NotEmpty @Size(max = 100) List<@Valid PetProfile> pets
    ) {}

    public record RehomingMatchRequest(@NotNull @Valid PetProfile pet) {}

    public record MatchResult(
        String adopterId, String petId, boolean eligible,
        int matchPercent, String rejectionReason, List<String> reasons,
        String adopterReport, String shelterReport
    ) {}

    public record MatchResponse(List<MatchResult> results) {}
}
