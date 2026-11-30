package kr.popollink.backend.application.api;

import kr.popollink.backend.application.domain.ApplicationStatus;
import kr.popollink.backend.application.persistence.AdoptionApplicationEntity;

import java.time.OffsetDateTime;

public record AdoptionApplicationResponse(
        Long id,
        String animalSourceId,
        String animalBreed,
        String animalImageUrl,
        String applicantName,
        String applicantEmail,
        String phoneNumber,
        String message,
        ApplicationStatus status,
        String adminNote,
        OffsetDateTime meetingAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static AdoptionApplicationResponse from(AdoptionApplicationEntity application,
                                                   Long viewerId,
                                                   boolean administrator) {
        boolean applicantViewing = application.getApplicant().getId().equals(viewerId);
        boolean contactVisible = applicantViewing || administrator;
        return new AdoptionApplicationResponse(application.getId(),
                application.getAnimal().getSourceId(), application.getAnimal().getBreed(),
                application.getAnimal().getImageUrl(), application.getApplicant().getName(),
                contactVisible ? application.getApplicant().getEmail() : null,
                contactVisible ? application.getPhoneNumber() : null,
                application.getMessage(), application.getStatus(),
                application.getAdminNote(), application.getMeetingAt(), application.getCreatedAt(), application.getUpdatedAt());
    }
}
