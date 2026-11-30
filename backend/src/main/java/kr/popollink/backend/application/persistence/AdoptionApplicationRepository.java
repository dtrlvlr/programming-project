package kr.popollink.backend.application.persistence;

import kr.popollink.backend.application.domain.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;

public interface AdoptionApplicationRepository extends JpaRepository<AdoptionApplicationEntity, Long> {
    Page<AdoptionApplicationEntity> findAllByApplicantIdOrderByCreatedAtDesc(Long applicantId, Pageable pageable);
    Page<AdoptionApplicationEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    boolean existsByApplicantIdAndAnimalIdAndStatus(Long applicantId, Long animalId, ApplicationStatus status);
    boolean existsByAnimalIdAndStatus(Long animalId, ApplicationStatus status);
    boolean existsByAnimalIdAndStatusIn(Long animalId, Collection<ApplicationStatus> statuses);
}
