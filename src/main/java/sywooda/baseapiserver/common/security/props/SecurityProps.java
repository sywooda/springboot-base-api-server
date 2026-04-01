package sywooda.baseapiserver.common.security.props;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;

import static java.time.temporal.ChronoUnit.MINUTES;

@Configuration(proxyBeanMethods = false)
@ConfigurationPropertiesScan
public class SecurityProps {

    @Validated
    @ConfigurationProperties(prefix = "web-security")
    public record WebSecurity(
            @NotNull(message = "CORS 설정 블록은 필수입니다.") @Valid Cors cors,
            @DefaultValue AuthorizeHttpRequest authorizeHttpRequest
    ) {
        public record Cors(
                @NotEmpty(message = "최소 1개 이상의 CORS Allowed Origin이 필요합니다.")
                List<String> allowedOrigin
        ) {}

        public record AuthorizeHttpRequest(
                @DefaultValue Matchers matchers
        ) {
            public record Matchers(
                    @DefaultValue List<String> permitAll,
                    @DefaultValue List<String> authenticated
            ) {}
        }
    }

    @Validated
    @ConfigurationProperties(prefix = "jwt-config")
    public record JwtConfig(
            @NotBlank(message = "JWT 발급자(Issuer) 설정이 누락되었습니다.") String issuer,
            @NotNull(message = "Access Token 설정 블록은 필수입니다.") @Valid Token access,
            @NotNull(message = "Refresh Token 설정 블록은 필수입니다.") @Valid Token refresh
    ) {
        public record Token(
                @NotBlank(message = "JWT Secret Key 설정이 누락되었습니다.") String secret,
                @NotNull(message = "JWT 만료 시간(Expiration) 설정이 누락되었습니다.") @DurationUnit(MINUTES) Duration expiration
        ) {}
    }

}
