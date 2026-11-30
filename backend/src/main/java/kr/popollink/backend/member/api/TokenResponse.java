package kr.popollink.backend.member.api;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds,
                            MemberResponse member) {}
