package kr.popollink.backend.member.api;

import kr.popollink.backend.member.domain.MemberRole;
import kr.popollink.backend.member.persistence.MemberEntity;

import java.time.OffsetDateTime;

public record MemberResponse(Long id, String name, String email, MemberRole role,
                             OffsetDateTime createdAt) {
    public static MemberResponse from(MemberEntity member) {
        return new MemberResponse(member.getId(), member.getName(), member.getEmail(),
                member.getRole(), member.getCreatedAt());
    }
}
