package kr.popollink.backend.owner.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kr.popollink.backend.matching.api.MatchModels.MatchResult;
import kr.popollink.backend.matching.api.MatchModels.PetProfile;

import java.util.List;

public record CreateRehomingReviewRequest(
        @NotNull @Valid PetProfile pet,
        @NotEmpty @Size(max = 10) List<@NotNull @Valid MatchResult> matches
) {}
