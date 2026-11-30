package kr.popollink.backend.member.security;

import kr.popollink.backend.member.persistence.MemberRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class MemberUserDetailsService implements UserDetailsService {
    private final MemberRepository repository;

    public MemberUserDetailsService(MemberRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return repository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(member -> User.withUsername(member.getEmail())
                        .password(member.getPasswordHash())
                        .authorities("ROLE_" + member.getRole().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("회원 정보를 찾을 수 없습니다."));
    }
}
