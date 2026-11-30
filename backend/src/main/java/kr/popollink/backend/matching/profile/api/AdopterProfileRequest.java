package kr.popollink.backend.matching.profile.api;

import jakarta.validation.constraints.*;

public record AdopterProfileRequest(
    @NotBlank @Pattern(regexp = "APARTMENT|HOUSE|OTHER") String homeType,
    boolean hasYard,
    @DecimalMin("0.0") @DecimalMax("24.0") double dailyAbsenceHours,
    boolean hasOtherPets,
    boolean otherPetsAreDogs,
    @NotBlank @Pattern(regexp = "LOW|MEDIUM|HIGH") String preferredActivity,
    @Min(0) @Max(2) int experienceLevel,
    @DecimalMin("0.0") double monthlyBudget,
    boolean availableForRehoming
) {}
