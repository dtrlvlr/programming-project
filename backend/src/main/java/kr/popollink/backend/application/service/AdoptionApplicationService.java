package kr.popollink.backend.application.service;

import kr.popollink.backend.animal.persistence.RescueAnimalEntity;
import kr.popollink.backend.animal.persistence.RescueAnimalRepository;
import kr.popollink.backend.application.api.AdoptionApplicationResponse;
import kr.popollink.backend.application.api.CreateApplicationRequest;
import kr.popollink.backend.application.domain.ApplicationStatus;
import kr.popollink.backend.application.persistence.AdoptionApplicationEntity;
import kr.popollink.backend.application.persistence.AdoptionApplicationRepository;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.member.persistence.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.OffsetDateTime;

@Service
public class AdoptionApplicationService {
    private final AdoptionApplicationRepository applicationRepository;
    private final MemberRepository memberRepository;
    private final RescueAnimalRepository animalRepository;

    public AdoptionApplicationService(AdoptionApplicationRepository applicationRepository,
                                      MemberRepository memberRepository,
                                      RescueAnimalRepository animalRepository) {
        this.applicationRepository = applicationRepository;
        this.memberRepository = memberRepository;
        this.animalRepository = animalRepository;
    }

    @Transactional
    public AdoptionApplicationResponse create(Long memberId, CreateApplicationRequest request) {
        MemberEntity applicant = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        RescueAnimalEntity animal = animalRepository.findBySourceIdAndActiveTrue(request.animalSourceId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "입양 가능한 개체를 찾을 수 없습니다."));

        if (applicationRepository.existsByAnimalIdAndStatusIn(animal.getId(),
                java.util.List.of(ApplicationStatus.ACCEPTED, ApplicationStatus.CONTACTED,
                        ApplicationStatus.MEETING_SCHEDULED, ApplicationStatus.COMPLETED))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 진행 중인 입양 신청이 있는 개체입니다.");
        }
        if (applicationRepository.existsByApplicantIdAndAnimalIdAndStatus(
                memberId, animal.getId(), ApplicationStatus.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 대기 중인 신청이 있습니다.");
        }

        AdoptionApplicationEntity application = applicationRepository.save(
                new AdoptionApplicationEntity(applicant, animal, request.phoneNumber().trim(), request.message().trim()));
        return AdoptionApplicationResponse.from(application, memberId, false);
    }

    @Transactional(readOnly = true)
    public Page<AdoptionApplicationResponse> findMine(Long memberId, Pageable pageable) {
        return applicationRepository.findAllByApplicantIdOrderByCreatedAtDesc(memberId, pageable)
                .map(application -> AdoptionApplicationResponse.from(application, memberId, false));
    }

    @Transactional
    public AdoptionApplicationResponse withdraw(Long memberId, Long applicationId) {
        AdoptionApplicationEntity application = getApplication(applicationId);
        if (!application.getApplicant().getId().equals(memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인의 신청만 철회할 수 있습니다.");
        }
        try {
            application.withdraw(memberId);
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
        return AdoptionApplicationResponse.from(application, memberId, false);
    }

    @Transactional(readOnly = true)
    public Page<AdoptionApplicationResponse> findAll(Pageable pageable, Long viewerId) {
        return applicationRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(application -> AdoptionApplicationResponse.from(application, viewerId, true));
    }

    @Transactional
    public AdoptionApplicationResponse decide(Long applicationId, ApplicationStatus decision, String adminNote,
                                               OffsetDateTime meetingAt, Long adminId) {
        if (decision == ApplicationStatus.PENDING || decision == ApplicationStatus.WITHDRAWN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "관리자가 설정할 수 없는 상태입니다.");
        }
        AdoptionApplicationEntity application = getApplication(applicationId);
        if (decision == ApplicationStatus.ACCEPTED
                && application.getStatus() != ApplicationStatus.ACCEPTED
                && applicationRepository.existsByAnimalIdAndStatusIn(application.getAnimal().getId(),
                java.util.List.of(ApplicationStatus.ACCEPTED, ApplicationStatus.CONTACTED,
                        ApplicationStatus.MEETING_SCHEDULED, ApplicationStatus.COMPLETED))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이 개체에는 이미 수락된 신청이 있습니다.");
        }
        try {
            application.decide(decision, adminNote, meetingAt);
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
        return AdoptionApplicationResponse.from(application, adminId, true);
    }

    private AdoptionApplicationEntity getApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청을 찾을 수 없습니다."));
    }
}
