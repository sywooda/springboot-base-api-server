package sywooda.baseapiserver.common.db.base.props;

public interface HikariProps {
    String poolName();
    Integer maximumPoolSize();
    Integer minimumIdle();
    Long connectionTimeout();
    Long maxLifetime();
}
