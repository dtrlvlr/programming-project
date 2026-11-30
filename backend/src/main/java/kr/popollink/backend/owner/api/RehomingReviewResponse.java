package kr.popollink.backend.owner.api;

import kr.popollink.backend.matching.api.MatchModels.MatchResult;
import kr.popollink.backend.matching.api.MatchModels.PetProfile;
import kr.popollink.backend.owner.domain.RehomingReviewStatus;
import kr.popollink.backend.owner.persistence.RehomingReviewRequestEntity;

import java.time.OffsetDateTime;
import java.util.List;

public record RehomingReviewResponse(
        Long id, String ownerName, String petName, String breed,
        PetProfile pet, List<MatchResult> matches, RehomingReviewStatus status,
        String adminNote, OffsetDateTime createdAt, OffsetDateTime reviewedAt
) {
    public static RehomingReviewResponse from(RehomingReviewRequestEntity entity,
                                              PetProfile pet, List<MatchResult> matches) {
        return new RehomingReviewResponse(entity.getId(), entity.getOwner().getName(),
                entity.getPetName(), entity.getBreed(), pet, matches, entity.getStatus(),
                entity.getAdminNote(), entity.getCreatedAt(), entity.getReviewedAt());
    }
}
