package kr.popollink.backend.matching.service;

import kr.popollink.backend.matching.api.MatchModels.*;
import kr.popollink.backend.matching.profile.service.AdopterMatchingProfileService;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class MatchService {
    private final CMatcherClient matcher;
    private final AdopterMatchingProfileService adopterProfiles;

    public MatchService(CMatcherClient matcher, AdopterMatchingProfileService adopterProfiles) {
        this.matcher = matcher;
        this.adopterProfiles = adopterProfiles;
    }

    public List<MatchResult> matchAdoption(AdoptionMatchRequest request) {
        List<MatchResult> results = new ArrayList<>();
        for (PetProfile pet : request.pets()) results.add(matcher.match(request.adopter(), pet, 0));
        results.sort(Comparator.comparing(MatchResult::eligible).reversed()
            .thenComparing(MatchResult::matchPercent, Comparator.reverseOrder())
            .thenComparing(MatchResult::petId, Comparator.nullsLast(String::compareTo)));
        return results;
    }

    public List<MatchResult> matchRehoming(RehomingMatchRequest request) {
        List<AdopterProfile> candidates = adopterProfiles.availableCandidates();
        List<MatchResult> results = new ArrayList<>();
        for (AdopterProfile adopter : candidates) results.add(matcher.match(adopter, request.pet(), 1));
        results.sort(Comparator.comparing(MatchResult::eligible).reversed()
            .thenComparing(MatchResult::matchPercent, Comparator.reverseOrder())
            .thenComparing(MatchResult::adopterId, Comparator.nullsLast(String::compareTo)));
        return results;
    }
}
