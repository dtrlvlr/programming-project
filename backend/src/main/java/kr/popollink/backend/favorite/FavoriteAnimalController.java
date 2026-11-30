package kr.popollink.backend.favorite;

import kr.popollink.backend.animal.domain.RescueAnimal;
import kr.popollink.backend.animal.persistence.RescueAnimalRepository;
import kr.popollink.backend.member.persistence.MemberRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@PreAuthorize("hasAnyRole('ADOPTER','OWNER')")
public class FavoriteAnimalController {
    private final FavoriteAnimalRepository favorites;
    private final MemberRepository members;
    private final RescueAnimalRepository animals;
    public FavoriteAnimalController(FavoriteAnimalRepository favorites, MemberRepository members, RescueAnimalRepository animals) {
        this.favorites = favorites; this.members = members; this.animals = animals;
    }
    @GetMapping
    @Transactional(readOnly = true)
    public List<RescueAnimal> list(@AuthenticationPrincipal Jwt jwt) {
        Long memberId = memberId(jwt);
        return favorites.findAllByMember_IdOrderByIdDesc(memberId).stream().map(f -> f.getAnimal().toModel()).toList();
    }
    @PostMapping("/{sourceId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@AuthenticationPrincipal Jwt jwt, @PathVariable String sourceId) {
        Long memberId = memberId(jwt);
        var animal = animals.findBySourceIdAndActiveTrue(sourceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "현재 공개 중인 동물을 찾을 수 없습니다."));
        if (favorites.findByMember_IdAndAnimal_Id(memberId, animal.getId()).isEmpty()) {
            var member = members.findById(memberId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
            favorites.save(new FavoriteAnimalEntity(member, animal));
        }
    }
    @DeleteMapping("/{sourceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable String sourceId) {
        Long memberId = memberId(jwt);
        var animal = animals.findFirstBySourceId(sourceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "동물을 찾을 수 없습니다."));
        favorites.findByMember_IdAndAnimal_Id(memberId, animal.getId()).ifPresent(favorites::delete);
    }
    private static Long memberId(Jwt jwt) { return ((Number) jwt.getClaim("memberId")).longValue(); }
}
