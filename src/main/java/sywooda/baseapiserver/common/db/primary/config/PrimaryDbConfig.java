package sywooda.baseapiserver.common.db.primary.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import sywooda.baseapiserver.common.db.base.config.AbstractDbConfig;
import sywooda.baseapiserver.common.db.base.config.RdbmsHealthIndicator;
import sywooda.baseapiserver.common.db.primary.props.PrimaryDbProps;

import javax.sql.DataSource;

@Configuration
@EnableJpaAuditing
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "sywooda.baseapiserver.common.db.primary.entity",
        entityManagerFactoryRef = "primaryEntityManagerFactory",
        transactionManagerRef = "primaryTransactionManager"
)
public class PrimaryDbConfig extends AbstractDbConfig {

    @Primary
    @Bean(name = "primaryDataSource")
    public DataSource primaryDataSource(PrimaryDbProps.Config dbProps) {
        HikariDataSource ds = createHikariDataSource(
                dbProps.jdbcUrl(),
                dbProps.username(),
                dbProps.password(),
                dbProps.driverClassName(),
                dbProps.hikari(),
                dbProps.connectionTestIgnore()
        );

        validateConnection(ds, dbProps.hikari().poolName(), dbProps.connectionTestIgnore());

        return ds;
    }

    @Primary
    @Bean(name = "primaryEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean primaryEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("primaryDataSource") DataSource dataSource,
            PrimaryDbProps.Config dbProps) {

        String ddlAuto = dbProps.connectionTestIgnore() ? "none" : dbProps.jpa().hibernate().ddlAuto();
        boolean showSql = dbProps.jpa().showSql();
        boolean formatSql = dbProps.jpa().properties().hibernate().formatSql();

        return builder
                .dataSource(dataSource)
                .packages("sywooda.baseapiserver.common.db.primary.entity")
                .persistenceUnit("primary")
                .properties(createHibernateProperties(ddlAuto, showSql, formatSql, dbProps.connectionTestIgnore()))
                .build();
    }

    @Primary
    @Bean(name = "primaryTransactionManager")
    public PlatformTransactionManager primaryTransactionManager(
            @Qualifier("primaryEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

    @Bean(name = "primaryHealthCheck")
    public RdbmsHealthIndicator primaryRdbmsHealthIndicator(
            @Qualifier("primaryDataSource") DataSource dataSource,
            PrimaryDbProps.Config dbProps) {
        return new RdbmsHealthIndicator(dataSource, "Primary MySQL", dbProps.connectionTestIgnore());
    }

}
