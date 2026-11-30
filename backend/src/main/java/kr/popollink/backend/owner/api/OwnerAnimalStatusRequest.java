package kr.popollink.backend.owner.api;

import jakarta.validation.constraints.NotNull;
import kr.popollink.backend.owner.domain.OwnerAnimalStatus;

public record OwnerAnimalStatusRequest(@NotNull OwnerAnimalStatus status) {}
