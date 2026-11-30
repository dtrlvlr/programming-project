package kr.popollink.backend.member.service;

import kr.popollink.backend.member.api.LoginRequest;
import kr.popollink.backend.member.api.MemberResponse;
import kr.popollink.backend.member.api.SignupRequest;
import kr.popollink.backend.member.api.TokenResponse;
import kr.popollink.backend.member.domain.MemberRole;
import kr.popollink.backend.member.persistence.MemberEntity;
import kr.popollink.backend.member.persistence.MemberRepository;
import kr.popollink.backend.member.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class MemberService {
    private final MemberRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public MemberService(MemberRepository repository, PasswordEncoder passwordEncoder,
                         AuthenticationManager authenticationManager, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        validatePasswordLength(request.password());
        String email = normalizeEmail(request.email());
        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
        }
        MemberRole role = request.role() == null ? MemberRole.ADOPTER : request.role();
        if (role == MemberRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "관리자 계정은 공개 회원가입으로 만들 수 없습니다.");
        }

        MemberEntity member = repository.save(new MemberEntity(
                request.name().trim(), email, passwordEncoder.encode(request.password()), role));
        return MemberResponse.from(member);
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        validatePasswordLength(request.password());
        String email = normalizeEmail(request.email());
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호를 확인해 주세요.");
        }

        MemberEntity member = repository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        JwtService.IssuedToken issued = jwtService.issue(member);
        return new TokenResponse(issued.value(), "Bearer", issued.expiresInSeconds(),
                MemberResponse.from(member));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static void validatePasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
        }
    }
}
