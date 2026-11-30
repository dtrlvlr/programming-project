package kr.popollink.backend.owner.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import kr.popollink.backend.owner.domain.OwnerAnimalStatus;

public interface OwnerAnimalRepository extends JpaRepository<OwnerAnimalEntity, Long> {
    Page<OwnerAnimalEntity> findAllByOwnerIdOrderByUpdatedAtDesc(Long ownerId, Pageable pageable);
    Optional<OwnerAnimalEntity> findByIdAndOwnerId(Long id, Long ownerId);
    Optional<OwnerAnimalEntity> findByIdAndStatus(Long id, OwnerAnimalStatus status);
}
