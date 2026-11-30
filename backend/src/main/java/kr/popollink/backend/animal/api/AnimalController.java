package kr.popollink.backend.animal.api;

import kr.popollink.backend.animal.domain.RescueAnimal;
import kr.popollink.backend.animal.persistence.RescueAnimalEntity;
import kr.popollink.backend.animal.persistence.RescueAnimalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/animals")
public class AnimalController {
    private static final int MAX_PAGE_SIZE = 100;
    private final RescueAnimalRepository repository;

    public AnimalController(RescueAnimalRepository repository) {
        this.repository = repository;
    }

    /** 현재 입양 후보 목록. 최신 동기화 순으로 페이지 단위 반환합니다. */
    @GetMapping
    public AnimalPageResponse list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String sex,
            @RequestParam(required = false) String species) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        Specification<RescueAnimalEntity> spec = (root, query, cb) -> cb.isTrue(root.get("active"));
        if (q != null && !q.isBlank()) {
            String term = "%" + q.trim().toLowerCase(java.util.Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("breed")), term), cb.like(cb.lower(root.get("color")), term),
                    cb.like(cb.lower(root.get("shelterName")), term), cb.like(cb.lower(root.get("rescuedPlace")), term),
                    cb.like(cb.lower(root.get("description")), term), cb.like(cb.lower(root.get("noticeNumber")), term),
                    cb.like(cb.lower(root.get("sourceId")), term)));
        }
        if (region != null && !region.isBlank()) {
            String term = "%" + region.trim().toLowerCase(java.util.Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> cb.or(cb.like(cb.lower(root.get("rescuedPlace")), term),
                    cb.like(cb.lower(root.get("shelterAddress")), term)));
        }
        if (sex != null && !sex.isBlank()) spec = spec.and((root, query, cb) -> cb.equal(root.get("sex"), sex));
        if (species != null && !species.isBlank()) {
            String speciesCode = switch (species.trim().toUpperCase(java.util.Locale.ROOT)) {
                case "DOG" -> "417000";
                case "CAT" -> "422400";
                default -> species.trim();
            };
            spec = spec.and((root, query, cb) -> cb.like(root.get("speciesCode"), "%" + speciesCode + "%"));
        }
        Page<RescueAnimal> result = repository.findAll(spec,
                        PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "syncedAt")))
                .map(entity -> entity.toModel());
        return AnimalPageResponse.from(result);
    }

    /** 공공 API 유기번호(desertionNo)로 개체 상세 조회 */
    @GetMapping("/{sourceId}")
    public RescueAnimal detail(@PathVariable String sourceId) {
        return repository.findBySourceIdAndActiveTrue(sourceId)
                .map(entity -> entity.toModel())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "입양 가능한 개체를 찾을 수 없습니다."));
    }

    public record AnimalPageResponse(java.util.List<RescueAnimal> items, int page, int size,
                                     long totalElements, int totalPages) {
        static AnimalPageResponse from(Page<RescueAnimal> result) {
            return new AnimalPageResponse(result.getContent(), result.getNumber(), result.getSize(),
                    result.getTotalElements(), result.getTotalPages());
        }
    }
}
