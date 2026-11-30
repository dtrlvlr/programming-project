package kr.popollink.backend.owner.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import kr.popollink.backend.matching.api.MatchModels.MatchResult;
import kr.popollink.backend.matching.api.MatchModels.PetProfile;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.member.persistence.MemberRepository;
import kr.popollink.backend.owner.api.CreateRehomingReviewRequest;
import kr.popollink.backend.owner.api.RehomingReviewResponse;
import kr.popollink.backend.owner.api.ReviewRehomingRequest;
import kr.popollink.backend.owner.domain.RehomingReviewStatus;
import kr.popollink.backend.owner.persistence.RehomingReviewRequestEntity;
import kr.popollink.backend.owner.persistence.RehomingReviewRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RehomingReviewService {
    private final RehomingReviewRequestRepository requests;
    private final MemberRepository members;
    private final ObjectMapper mapper;

    public RehomingReviewService(RehomingReviewRequestRepository requests,
                                 MemberRepository members, ObjectMapper mapper) {
        this.requests = requests;
        this.members = members;
        this.mapper = mapper;
    }

    @Transactional
    public RehomingReviewResponse submit(Long ownerId, CreateRehomingReviewRequest request) {
        MemberEntity owner = members.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        try {
            var entity = requests.save(new RehomingReviewRequestEntity(owner,
                    request.pet().name(), request.pet().breed(),
                    mapper.writeValueAsString(request.pet()), mapper.writeValueAsString(request.matches())));
            return toResponse(entity);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "역방향 매칭 결과를 저장하지 못했습니다.");
        }
    }

    @Transactional(readOnly = true)
    public Page<RehomingReviewResponse> queue(RehomingReviewStatus status, Pageable pageable) {
        return requests.findAllByStatusOrderByCreatedAtDesc(status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<RehomingReviewResponse> mine(Long ownerId, Pageable pageable) {
        return requests.findAllByOwner_IdOrderByCreatedAtDesc(ownerId, pageable).map(this::toResponse);
    }

    @Transactional
    public RehomingReviewResponse review(Long requestId, Long adminId, ReviewRehomingRequest request) {
        MemberEntity admin = members.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        RehomingReviewRequestEntity entity = requests.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "요청을 찾을 수 없습니다."));
        if (request.status() == RehomingReviewStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "검토 완료 또는 반려를 선택해 주세요.");
        }
        try {
            entity.review(request.status(), request.adminNote(), admin);
            return toResponse(entity);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    private RehomingReviewResponse toResponse(RehomingReviewRequestEntity entity) {
        try {
            PetProfile pet = mapper.readValue(entity.getPetJson(), PetProfile.class);
            List<MatchResult> matches = mapper.readValue(entity.getMatchesJson(), new TypeReference<>() {});
            return RehomingReviewResponse.from(entity, pet, matches);
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "저장된 역방향 매칭 결과를 읽지 못했습니다.");
        }
    }
}
