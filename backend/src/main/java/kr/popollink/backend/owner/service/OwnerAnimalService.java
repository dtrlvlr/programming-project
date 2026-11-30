package kr.popollink.backend.owner.service;

import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.member.persistence.MemberRepository;
import kr.popollink.backend.owner.api.OwnerAnimalRequest;
import kr.popollink.backend.owner.api.OwnerAnimalResponse;
import kr.popollink.backend.owner.domain.OwnerAnimalStatus;
import kr.popollink.backend.owner.persistence.OwnerAnimalEntity;
import kr.popollink.backend.owner.persistence.OwnerAnimalRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OwnerAnimalService {
    private final OwnerAnimalRepository animalRepository;
    private final MemberRepository memberRepository;
    private final AnimalImageStorageService imageStorage;

    public OwnerAnimalService(OwnerAnimalRepository animalRepository, MemberRepository memberRepository,
                              AnimalImageStorageService imageStorage) {
        this.animalRepository = animalRepository;
        this.memberRepository = memberRepository;
        this.imageStorage = imageStorage;
    }

    @Transactional
    public OwnerAnimalResponse create(Long ownerId, OwnerAnimalRequest request, MultipartFile image) {
        MemberEntity owner = memberRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        String imageUrl = imageStorage.save(image);
        OwnerAnimalEntity animal = new OwnerAnimalEntity(owner, request.displayName(), request.breed(),
                request.ageText(), request.weightKg(), request.sex(), request.neutered(),
                request.activityLevel(), request.description(), imageUrl, request.tags(), request.requiresYard(),
                request.maxAloneHours(), request.compatibleWithDogs(), request.compatibleWithCats(),
                request.beginnerFriendly(), request.monthlyCost());
        return OwnerAnimalResponse.from(animalRepository.save(animal));
    }

    @Transactional(readOnly = true)
    public Page<OwnerAnimalResponse> findMine(Long ownerId, Pageable pageable) {
        return animalRepository.findAllByOwnerIdOrderByUpdatedAtDesc(ownerId, pageable)
                .map(OwnerAnimalResponse::from);
    }

    @Transactional(readOnly = true)
    public OwnerAnimalResponse findOne(Long ownerId, Long animalId) {
        return OwnerAnimalResponse.from(getOwnedAnimal(ownerId, animalId));
    }

    @Transactional
    public OwnerAnimalResponse update(Long ownerId, Long animalId, OwnerAnimalRequest request, MultipartFile image) {
        OwnerAnimalEntity animal = getOwnedAnimal(ownerId, animalId);
        String previousImage = animal.getImageUrl();
        String replacementImage = imageStorage.save(image);
        animal.update(request.displayName(), request.breed(), request.ageText(), request.weightKg(),
                request.sex(), request.neutered(), request.activityLevel(), request.description(),
                replacementImage, request.tags(), request.requiresYard(), request.maxAloneHours(),
                request.compatibleWithDogs(), request.compatibleWithCats(), request.beginnerFriendly(), request.monthlyCost());
        OwnerAnimalEntity saved = animalRepository.save(animal);
        if (replacementImage != null && previousImage != null && !previousImage.equals(replacementImage)) {
            imageStorage.delete(previousImage);
        }
        return OwnerAnimalResponse.from(saved);
    }

    @Transactional
    public OwnerAnimalResponse setStatus(Long ownerId, Long animalId, OwnerAnimalStatus status) {
        OwnerAnimalEntity animal = getOwnedAnimal(ownerId, animalId);
        animal.setStatus(status);
        return OwnerAnimalResponse.from(animalRepository.save(animal));
    }

    private OwnerAnimalEntity getOwnedAnimal(Long ownerId, Long animalId) {
        return animalRepository.findByIdAndOwnerId(animalId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "등록한 개체를 찾을 수 없습니다."));
    }
}
