package sywooda.baseapiserver.common.db.base.config;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.boot.jdbc.health.DataSourceHealthIndicator;

import javax.sql.DataSource;

public class RdbmsHealthIndicator implements HealthIndicator {

    private final DataSourceHealthIndicator delegate;
    private final boolean isIgnoreMode;
    private final String dbName;

    public RdbmsHealthIndicator(DataSource dataSource, String dbName, boolean isIgnoreMode) {
        this.delegate = new DataSourceHealthIndicator(dataSource);
        this.dbName = dbName;
        this.isIgnoreMode = isIgnoreMode;
    }

    @Override
    public Health health() {
        if (isIgnoreMode) {
            return Health.up()
                    .withDetail("database", dbName)
                    .withDetail("status", "Bypassed")
                    .withDetail("message", "connection-test-ignore: true 설정에 의해 상태 체크 생략")
                    .build();
        }

        return delegate.health();
    }
}
