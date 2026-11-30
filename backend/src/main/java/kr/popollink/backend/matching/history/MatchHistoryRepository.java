package kr.popollink.backend.matching.history;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchHistoryRepository extends JpaRepository<MatchHistoryEntity, Long> {
    Page<MatchHistoryEntity> findAllByMember_IdOrderByCreatedAtDesc(Long memberId, Pageable pageable);
}
