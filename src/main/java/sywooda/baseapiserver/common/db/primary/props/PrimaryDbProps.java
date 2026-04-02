package sywooda.baseapiserver.common.db.primary.props;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;
import sywooda.baseapiserver.common.db.base.props.HikariProps;

@Configuration(proxyBeanMethods = false)
@ConfigurationPropertiesScan
public class PrimaryDbProps {

    @Validated
    @ConfigurationProperties(prefix = "custom.datasource.primary")
    public record Config(
            @DefaultValue("false") boolean connectionTestIgnore,
            @NotBlank(message = "Primary JDBC URL은 필수입니다.") String jdbcUrl,
            @NotBlank String username,
            @NotBlank String password,
            @NotBlank String driverClassName,
            @NotNull(message = "Primary Hikari 설정 블록은 필수입니다.") @Valid Hikari hikari,
            Jpa jpa
    ) {
        public record Hikari(
                @NotBlank String poolName,
                @NotNull Integer maximumPoolSize,
                @NotNull Integer minimumIdle,
                @NotNull Long connectionTimeout,
                @NotNull Long maxLifetime
        ) implements HikariProps {} // 🌟 외부 인터페이스 상속

        public record Jpa(
                @DefaultValue Hibernate hibernate,
                @DefaultValue("false") boolean showSql,
                @DefaultValue Properties properties
        ) {
            public record Hibernate(@DefaultValue("none") String ddlAuto) {}
            public record Properties(@DefaultValue HibernateProp hibernate) {
                public record HibernateProp(@DefaultValue("false") boolean formatSql) {}
            }
        }
    }
}
