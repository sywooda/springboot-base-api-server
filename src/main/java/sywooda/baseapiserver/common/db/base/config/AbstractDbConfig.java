package sywooda.baseapiserver.common.db.base.config;

import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import sywooda.baseapiserver.common.db.base.props.HikariProps;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public abstract class AbstractDbConfig {

    protected HikariDataSource createHikariDataSource(
            String jdbcUrl, String username, String password, String driverClassName,
            HikariProps h, boolean connectionTestIgnore) {

        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(jdbcUrl);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setDriverClassName(driverClassName);
        ds.setPoolName(h.poolName());
        ds.setMaximumPoolSize(h.maximumPoolSize());
        ds.setMaxLifetime(h.maxLifetime());

        if (connectionTestIgnore) {
            ds.setInitializationFailTimeout(-1);
            ds.setMinimumIdle(0);
            ds.setConnectionTimeout(250L);
        } else {
            ds.setMinimumIdle(h.minimumIdle());
            ds.setConnectionTimeout(h.connectionTimeout());
        }

        return ds;
    }

    protected Map<String, Object> createHibernateProperties(String ddlAuto, Boolean showSql, Boolean formatSql, boolean connectionTestIgnore) {
        if (ddlAuto == null && showSql == null && formatSql == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> map = HashMap.newHashMap(3);
        if (ddlAuto != null) map.put("hibernate.hbm2ddl.auto", ddlAuto);
        if (showSql != null) map.put("hibernate.show_sql", showSql);
        if (formatSql != null) map.put("hibernate.format_sql", formatSql);

        if (connectionTestIgnore) {
            map.put("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
            map.put("hibernate.boot.allow_jdbc_metadata_access", false);
        }

        return map;
    }

    protected void validateConnection(DataSource dataSource, String dbName, boolean connectionTestIgnore) {
        log.info("⏳ [{}] DB 연결 상태를 검증합니다...", dbName);

        try (Connection conn = dataSource.getConnection()) {
            log.info("✅ [{}] DB 연결 검증 완료! (URL: {})", dbName, conn.getMetaData().getURL());
        } catch (SQLException e) {
            if (connectionTestIgnore) {
                log.warn("\n\n=========================================================================================================================================================================================================");
                log.warn("⚠️ [{}] DB 연결 실패! 하지만 'connection-test-ignore: true' 설정에 의해 기동을 계속합니다.", dbName);
                log.warn("⚠️ 주의: 해당 DB에 접근하는 API 호출 시 런타임 에러가 발생할 수 있습니다.");
                log.warn("\n=========================================================================================================================================================================================================\n");
            } else {
                log.error("\n\n=========================================================================================================================================================================================================");
                log.error("🚨 [FATAL ERROR] {} DB 연결 실패! 애플리케이션 기동을 즉시 중단합니다.", dbName);
                log.error("🚨 상세 원인: {}", e.getMessage());
                log.error("\n=========================================================================================================================================================================================================\n");

                // Fail-Fast
                throw new IllegalStateException("Fail-Fast: " + dbName + " DB 연결 실패", e);
            }
        }
    }

}
