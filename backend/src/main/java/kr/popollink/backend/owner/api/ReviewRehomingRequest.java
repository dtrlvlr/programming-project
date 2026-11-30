package kr.popollink.backend.owner.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.popollink.backend.owner.domain.RehomingReviewStatus;

public record ReviewRehomingRequest(
        @NotNull RehomingReviewStatus status,
        @Size(max = 1000) String adminNote
) {}
