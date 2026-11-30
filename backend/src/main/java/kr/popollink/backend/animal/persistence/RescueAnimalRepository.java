package kr.popollink.backend.animal.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RescueAnimalRepository extends JpaRepository<RescueAnimalEntity, Long>, JpaSpecificationExecutor<RescueAnimalEntity> {
    List<RescueAnimalEntity> findAllBySourceAndSourceIdIn(String source, Collection<String> sourceIds);
    Page<RescueAnimalEntity> findAllByActiveTrue(Pageable pageable);
    Optional<RescueAnimalEntity> findBySourceIdAndActiveTrue(String sourceId);
    Optional<RescueAnimalEntity> findFirstBySourceId(String sourceId);
}
