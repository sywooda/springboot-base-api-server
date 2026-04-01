package sywooda.baseapiserver.common.db.props;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Configuration(proxyBeanMethods = false)
@ConfigurationPropertiesScan
public class DbProps {

    public interface HikariProps {
        String poolName();
        Integer maximumPoolSize();
        Integer minimumIdle();
        Long connectionTimeout();
        Long maxLifetime();
    }

    @Validated
    @ConfigurationProperties(prefix = "spring.datasource.primary")
    public record Primary(
            @NotBlank(message = "JDBC URL은 필수입니다.") String jdbcUrl,
            @NotBlank String username,
            @NotBlank String password,
            @NotBlank String driverClassName,
            @NotNull(message = "Hikari 설정 블록은 필수입니다.") @Valid Hikari hikari,
            Jpa jpa
    ) {
        public record Hikari(
                @NotBlank String poolName,
                @NotNull Integer maximumPoolSize,
                @NotNull Integer minimumIdle,
                @NotNull Long connectionTimeout,
                @NotNull Long maxLifetime
        ) implements HikariProps {}

        public record Jpa(
                @DefaultValue Hibernate hibernate,
                @DefaultValue("false") Boolean showSql,
                @DefaultValue Properties properties
        ) {
            public record Hibernate(@DefaultValue("none") String ddlAuto) {}
            public record Properties(@DefaultValue HibernateProp hibernate) {
                public record HibernateProp(@DefaultValue("false") Boolean formatSql) {}
            }
        }
    }

    @Validated
    @ConfigurationProperties(prefix = "spring.datasource.secondary")
    public record Secondary(
            @NotBlank(message = "JDBC URL은 필수입니다.") String jdbcUrl,
            @NotBlank String username,
            @NotBlank String password,
            @NotBlank String driverClassName,
            @NotNull(message = "Hikari 설정 블록은 필수입니다.") @Valid Hikari hikari,
            Jpa jpa
    ) {
        public record Hikari(
                @NotBlank String poolName,
                @NotNull Integer maximumPoolSize,
                @NotNull Integer minimumIdle,
                @NotNull Long connectionTimeout,
                @NotNull Long maxLifetime
        ) implements HikariProps {}

        public record Jpa(
                @DefaultValue Hibernate hibernate,
                @DefaultValue("false") Boolean showSql,
                @DefaultValue Properties properties
        ) {
            public record Hibernate(@DefaultValue("none") String ddlAuto) {}
            public record Properties(@DefaultValue HibernateProp hibernate) {
                public record HibernateProp(@DefaultValue("false") Boolean formatSql) {}
            }
        }
    }

}
