package kr.popollink.backend.matching.history;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kr.popollink.backend.member.persistence.MemberRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/matches/history")
@PreAuthorize("hasAnyRole('ADOPTER','OWNER')")
public class MatchHistoryController {
    private final MatchHistoryRepository histories; private final MemberRepository members; private final ObjectMapper mapper;
    public MatchHistoryController(MatchHistoryRepository histories, MemberRepository members, ObjectMapper mapper){this.histories=histories;this.members=members;this.mapper=mapper;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public void save(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody SaveRequest request){
        if(!List.of("adoption","rehoming").contains(request.type())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"알 수 없는 매칭 종류입니다.");
        if(!request.results().isArray()||request.results().size()>20)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"매칭 기록은 배열 형태로 최대 20개까지 저장할 수 있습니다.");
        try{var member=members.findById(memberId(jwt)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));histories.save(new MatchHistoryEntity(member,request.type(),mapper.writeValueAsString(request.results())));}
        catch(com.fasterxml.jackson.core.JsonProcessingException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"매칭 기록을 저장할 수 없습니다.");}
    }
    @GetMapping public List<HistoryResponse> mine(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
        if(size<1||size>50)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"size는 1~50이어야 합니다.");
        return histories.findAllByMember_IdOrderByCreatedAtDesc(memberId(jwt),PageRequest.of(Math.max(0,page),size,Sort.by(Sort.Direction.DESC,"createdAt"))).stream().map(h->{try{return new HistoryResponse(h.getId(),h.getType(),mapper.readTree(h.getResultsJson()),h.getCreatedAt());}catch(Exception e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"매칭 기록을 읽지 못했습니다.");}}).toList();
    }
    private static Long memberId(Jwt jwt){return ((Number)jwt.getClaim("memberId")).longValue();}
    public record SaveRequest(@NotBlank String type,@NotNull JsonNode results){}
    public record HistoryResponse(Long id,String type,JsonNode results,java.time.OffsetDateTime createdAt){}
}
