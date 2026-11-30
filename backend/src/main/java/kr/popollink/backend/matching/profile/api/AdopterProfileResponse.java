package kr.popollink.backend.matching.profile.api;

import kr.popollink.backend.matching.profile.domain.AdopterMatchingProfileEntity;
import java.time.OffsetDateTime;

public record AdopterProfileResponse(
    Long memberId, String name, String homeType, boolean hasYard,
    double dailyAbsenceHours, boolean hasOtherPets, boolean otherPetsAreDogs,
    String preferredActivity, int experienceLevel, double monthlyBudget,
    boolean availableForRehoming, OffsetDateTime updatedAt
) {
    public static AdopterProfileResponse from(AdopterMatchingProfileEntity p) {
        return new AdopterProfileResponse(p.getMember().getId(), p.getMember().getName(),
            p.getHomeType(), p.isHasYard(), p.getDailyAbsenceHours(), p.isHasOtherPets(),
            p.isOtherPetsAreDogs(), p.getPreferredActivity().name(), p.getExperienceLevel(),
            p.getMonthlyBudget(), p.isAvailableForRehoming(), p.getUpdatedAt());
    }
}
