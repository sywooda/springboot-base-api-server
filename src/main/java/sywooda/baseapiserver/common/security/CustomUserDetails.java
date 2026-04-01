package sywooda.baseapiserver.common.security;

import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public record CustomUserDetails(
        String userId,
        String role,
        Collection<? extends GrantedAuthority> authorities
) implements UserDetails {

    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return ""; // JWT Stateless 인증에서는 패스워드가 전혀 필요 없으므로 빈 문자열 반환
    }

    @Override
    public @NonNull String getUsername() {
        return this.userId; // 고유 식별자로 지정
    }

    // ================================================================
    // Stateless API 서버이므로, 사용자 상태 체크는 모두 true로 개방
    // 실제 상태(정지, 탈퇴 등)는 DB 조회나 RTR(Refresh Token) 검증 시 차단
    // ================================================================

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
