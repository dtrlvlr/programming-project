package kr.popollink.backend.member.api;

import jakarta.validation.Valid;
import kr.popollink.backend.member.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final MemberService memberService;

    public AuthController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse signup(@Valid @RequestBody SignupRequest request) {
        return memberService.signup(request);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return memberService.login(request);
    }

    @GetMapping("/me")
    public CurrentMemberResponse current(@AuthenticationPrincipal Jwt jwt) {
        return new CurrentMemberResponse(((Number) jwt.getClaim("memberId")).longValue(), jwt.getClaimAsString("name"),
                jwt.getSubject(), jwt.getClaimAsString("role"));
    }

    public record CurrentMemberResponse(Long id, String name, String email, String role) {}
}
