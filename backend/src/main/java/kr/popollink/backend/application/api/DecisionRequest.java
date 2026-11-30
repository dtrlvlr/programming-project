package kr.popollink.backend.application.api;

import jakarta.validation.constraints.NotNull;
import kr.popollink.backend.application.domain.ApplicationStatus;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record DecisionRequest(@NotNull ApplicationStatus status,
                              @Size(max = 1000) String adminNote,
                              OffsetDateTime meetingAt) {}
