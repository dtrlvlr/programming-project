package kr.popollink.backend.favorite;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteAnimalRepository extends JpaRepository<FavoriteAnimalEntity, Long> {
    List<FavoriteAnimalEntity> findAllByMember_IdOrderByIdDesc(Long memberId);
    Optional<FavoriteAnimalEntity> findByMember_IdAndAnimal_Id(Long memberId, Long animalId);
}
