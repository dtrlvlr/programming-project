package kr.popollink.backend.search;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import kr.popollink.backend.member.persistence.MemberRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController @RequestMapping("/api/saved-searches") @PreAuthorize("hasAnyRole('ADOPTER','OWNER')")
public class SavedSearchController {
    private final SavedSearchRepository searches; private final MemberRepository members;
    public SavedSearchController(SavedSearchRepository searches,MemberRepository members){this.searches=searches;this.members=members;}
    @GetMapping @Transactional(readOnly=true) public List<SavedSearchResponse> list(@AuthenticationPrincipal Jwt jwt){return searches.findAllByMember_IdOrderByCreatedAtDesc(id(jwt)).stream().map(SavedSearchResponse::from).toList();}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public SavedSearchResponse save(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody SaveSavedSearch request){Long memberId=id(jwt);if(searches.countByMember_Id(memberId)>=10)throw new ResponseStatusException(HttpStatus.CONFLICT,"저장 검색은 최대 10개까지 만들 수 있습니다.");var member=members.findById(memberId).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));return SavedSearchResponse.from(searches.save(new SavedSearchEntity(member,request.name().trim(),blankToNull(request.query()),blankToNull(request.region()),blankToNull(request.sex()),blankToNull(request.species()))));}
    @DeleteMapping("/{searchId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@AuthenticationPrincipal Jwt jwt,@PathVariable Long searchId){var search=searches.findByIdAndMember_Id(searchId,id(jwt)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"저장 검색을 찾을 수 없습니다."));searches.delete(search);}
    @PostMapping("/{searchId}/observe") @Transactional public ObserveResponse observe(@AuthenticationPrincipal Jwt jwt,@PathVariable Long searchId,@Valid @RequestBody ObserveSearch request){var search=searches.findByIdAndMember_Id(searchId,id(jwt)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"저장 검색을 찾을 수 없습니다."));java.util.Set<String> previous=search.getObservedSourceIds()==null?null:new java.util.HashSet<>(java.util.Arrays.asList(search.getObservedSourceIds().split(",")));java.util.List<String> added=previous==null?java.util.List.of():request.sourceIds().stream().filter(sourceId->!previous.contains(sourceId)).toList();search.setObservedSourceIds(String.join(",",request.sourceIds()));return new ObserveResponse(added);}
    private static Long id(Jwt jwt){return ((Number)jwt.getClaim("memberId")).longValue();} private static String blankToNull(String value){return value==null||value.isBlank()?null:value.trim();}
    public record SaveSavedSearch(@NotBlank @Size(max=80) String name,@Size(max=120) String query,@Size(max=120) String region,@Size(max=30) String sex,@Size(max=80) String species){}
    public record ObserveSearch(@NotNull @Size(max=100) List<@NotBlank @Size(max=80) String> sourceIds){}
    public record ObserveResponse(List<String> newSourceIds){}
    public record SavedSearchResponse(Long id,String name,String query,String region,String sex,String species){static SavedSearchResponse from(SavedSearchEntity e){return new SavedSearchResponse(e.getId(),e.getName(),e.getQuery(),e.getRegion(),e.getSex(),e.getSpecies());}}
}
