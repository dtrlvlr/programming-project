package kr.popollink.backend.matching.profile.persistence;

import kr.popollink.backend.matching.profile.domain.AdopterMatchingProfileEntity;
import kr.popollink.backend.member.domain.MemberRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AdopterMatchingProfileRepository extends JpaRepository<AdopterMatchingProfileEntity, Long> {
    Optional<AdopterMatchingProfileEntity> findByMember_Id(Long memberId);

    @Query("select p from AdopterMatchingProfileEntity p join fetch p.member m " +
           "where p.availableForRehoming = true and m.role = :role order by p.updatedAt desc")
    List<AdopterMatchingProfileEntity> findRehomingCandidates(@Param("role") MemberRole role);
}

