package kr.popollink.backend.owner.persistence;

import kr.popollink.backend.owner.domain.RehomingReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RehomingReviewRequestRepository extends JpaRepository<RehomingReviewRequestEntity, Long> {
    Page<RehomingReviewRequestEntity> findAllByStatusOrderByCreatedAtDesc(
            RehomingReviewStatus status, Pageable pageable);
    Page<RehomingReviewRequestEntity> findAllByOwner_IdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);
}
