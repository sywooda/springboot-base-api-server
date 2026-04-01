package sywooda.baseapiserver.common.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Component;
import sywooda.baseapiserver.common.security.CustomUserDetails;
import sywooda.baseapiserver.common.security.props.SecurityProps;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtTokenProvider {

    private static final String AUTHORITIES_KEY = "USER_AUTH";

    private final SecurityProps.JwtConfig jwtConfig;
    private final SecretKey accessSecretKey;
    private final SecretKey refreshSecretKey;

    public JwtTokenProvider(SecurityProps.JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
        this.accessSecretKey = Keys.hmacShaKeyFor(jwtConfig.access().secret().getBytes(StandardCharsets.UTF_8));
        this.refreshSecretKey = Keys.hmacShaKeyFor(jwtConfig.refresh().secret().getBytes(StandardCharsets.UTF_8));
    }

    // Access Token 생성
    public String createAccessToken(Authentication authentication) {
        return createToken(authentication, jwtConfig.access().expiration().toMillis(), accessSecretKey);
    }

    // Refresh Token 생성
    public String createRefreshToken(Authentication authentication) {
        return createToken(authentication, jwtConfig.refresh().expiration().toMillis(), refreshSecretKey);
    }

    private String createToken(Authentication authentication, long expirationMillis, SecretKey secretKey) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + expirationMillis);

        String userId;
        if (authentication.getPrincipal() instanceof CustomUserDetails customUser) {
            userId = customUser.userId();
        } else {
            // Fail-Fast
            throw new IllegalArgumentException("JWT 발급 실패: 지원하지 않는 인증 주체(Principal)입니다.");
        }

        String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .subject(userId)
                .claim(AUTHORITIES_KEY, authorities)
                .issuer(jwtConfig.issuer())
                .issuedAt(now)
                .expiration(validity)
                .signWith(secretKey, Jwts.SIG.HS512)
                .compact();
    }

    // Access Token 복호화 및 Authentication 객체 생성
    public Authentication getAuthentication(String accessToken) {
        Claims claims = parseClaims(accessToken, accessSecretKey);

        // 권한(Authorities) 문자열 추출 (예: "ROLE_USER, ROLE_ADMIN")
        String authString = claims.get(AUTHORITIES_KEY, String.class);
        Collection<? extends GrantedAuthority> authorities = AuthorityUtils.commaSeparatedStringToAuthorityList(authString);

        String userId = claims.getSubject();

        CustomUserDetails principal = new CustomUserDetails(userId, authString, authorities);

        return new UsernamePasswordAuthenticationToken(principal, accessToken, authorities);
    }

    // Access Token 유효성 검증
    public boolean validateAccessToken(String token) {
        return validateToken(token, accessSecretKey);
    }

    private boolean validateToken(String token, SecretKey secretKey) {
        try {
            parseClaims(token, secretKey);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.trace("유효하지 않은 JWT 토큰입니다. 예외: {}", e.getMessage());
            return false;
        }
    }

    private Claims parseClaims(String token, SecretKey secretKey) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
