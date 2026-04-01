package sywooda.baseapiserver.common.db.config;

import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import sywooda.baseapiserver.common.db.props.DbProps;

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
            DbProps.HikariProps h) {

        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(jdbcUrl);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setDriverClassName(driverClassName);
        ds.setPoolName(h.poolName());
        ds.setMaximumPoolSize(h.maximumPoolSize());
        ds.setMinimumIdle(h.minimumIdle());
        ds.setConnectionTimeout(h.connectionTimeout());
        ds.setMaxLifetime(h.maxLifetime());

        return ds;
    }

    protected Map<String, Object> createHibernateProperties(String ddlAuto, Boolean showSql, Boolean formatSql) {
        if (ddlAuto == null && showSql == null && formatSql == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> map = HashMap.newHashMap(3);
        if (ddlAuto != null) map.put("hibernate.hbm2ddl.auto", ddlAuto);
        if (showSql != null) map.put("hibernate.show_sql", showSql);
        if (formatSql != null) map.put("hibernate.format_sql", formatSql);

        return map;
    }

    protected void validateConnection(DataSource dataSource, String dbName) {
        log.info("⏳ [{}] DB 연결 상태를 검증합니다...", dbName);

        try (Connection conn = dataSource.getConnection()) {
            log.info("✅ [{}] DB 연결 검증 완료! (URL: {})", dbName, conn.getMetaData().getURL());
        } catch (SQLException e) {
            log.error("\n\n=========================================================================================================================================================================================================");
            log.error("🚨 [FATAL ERROR] {} DB 연결 실패! 애플리케이션 기동을 즉시 중단합니다.", dbName);
            log.error("🚨 상세 원인: {}", e.getMessage());
            log.error("\n=========================================================================================================================================================================================================\n");

            // Fail-Fast
            throw new IllegalStateException("Fail-Fast: " + dbName + " DB 연결 실패", e);
        }
    }

}
