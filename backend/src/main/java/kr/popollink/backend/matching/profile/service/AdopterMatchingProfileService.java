package kr.popollink.backend.matching.profile.service;

import kr.popollink.backend.animal.domain.ActivityLevel;
import kr.popollink.backend.matching.api.MatchModels.AdopterProfile;
import kr.popollink.backend.matching.profile.api.AdopterProfileRequest;
import kr.popollink.backend.matching.profile.api.AdopterProfileResponse;
import kr.popollink.backend.matching.profile.domain.AdopterMatchingProfileEntity;
import kr.popollink.backend.matching.profile.persistence.AdopterMatchingProfileRepository;
import kr.popollink.backend.member.domain.MemberRole;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.member.persistence.MemberRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class AdopterMatchingProfileService {
    private final AdopterMatchingProfileRepository profiles;
    private final MemberRepository members;

    public AdopterMatchingProfileService(AdopterMatchingProfileRepository profiles, MemberRepository members) {
        this.profiles = profiles;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public AdopterProfileResponse findMine(Long memberId) {
        return profiles.findByMember_Id(memberId).map(AdopterProfileResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "저장된 생활 프로필이 없습니다."));
    }

    @Transactional
    public AdopterProfileResponse save(Long memberId, AdopterProfileRequest request) {
        MemberEntity member = members.findById(memberId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (member.getRole() != MemberRole.ADOPTER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "입양 희망자 계정만 프로필을 저장할 수 있습니다.");
        }
        ActivityLevel activity = ActivityLevel.valueOf(request.preferredActivity());
        AdopterMatchingProfileEntity profile = profiles.findByMember_Id(memberId)
            .orElseGet(() -> new AdopterMatchingProfileEntity(member, request.homeType(), request.hasYard(),
                request.dailyAbsenceHours(), request.hasOtherPets(), request.otherPetsAreDogs(), activity,
                request.experienceLevel(), request.monthlyBudget(), request.availableForRehoming()));
        profile.update(request.homeType(), request.hasYard(), request.dailyAbsenceHours(),
            request.hasOtherPets(), request.otherPetsAreDogs(), activity, request.experienceLevel(),
            request.monthlyBudget(), request.availableForRehoming());
        return AdopterProfileResponse.from(profiles.save(profile));
    }

    @Transactional(readOnly = true)
    public List<AdopterProfile> availableCandidates() {
        return profiles.findRehomingCandidates(MemberRole.ADOPTER).stream()
            .map(p -> new AdopterProfile(String.valueOf(p.getMember().getId()), p.getMember().getName(),
                p.getHomeType(), p.isHasYard(), p.getDailyAbsenceHours(), p.isHasOtherPets(),
                p.isOtherPetsAreDogs(), p.getPreferredActivity().name(), p.getExperienceLevel(),
                p.getMonthlyBudget()))
            .toList();
    }
}

