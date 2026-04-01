package sywooda.baseapiserver.common.db.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import sywooda.baseapiserver.common.db.props.DbProps;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "sywooda.baseapiserver.common.db.entity.secondary",
        entityManagerFactoryRef = "secondaryEntityManagerFactory",
        transactionManagerRef = "secondaryTransactionManager"
)
public class SecondaryDbConfig extends AbstractDbConfig {

    @Bean(name = "secondaryDataSource")
    public DataSource secondaryDataSource(DbProps.Secondary dbProps) {
        HikariDataSource ds = createHikariDataSource(
                dbProps.jdbcUrl(),
                dbProps.username(),
                dbProps.password(),
                dbProps.driverClassName(),
                dbProps.hikari()
        );

        validateConnection(ds, dbProps.hikari().poolName());

        return ds;
    }

    @Bean(name = "secondaryEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean secondaryEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("secondaryDataSource") DataSource dataSource,
            DbProps.Secondary dbProps) {

        String ddlAuto = dbProps.jpa().hibernate().ddlAuto();
        Boolean showSql = dbProps.jpa().showSql();
        Boolean formatSql = dbProps.jpa().properties().hibernate().formatSql();

        return builder
                .dataSource(dataSource)
                .packages("sywooda.baseapiserver.common.db.entity.secondary")
                .persistenceUnit("secondary")
                .properties(createHibernateProperties(ddlAuto, showSql, formatSql))
                .build();
    }

    @Bean(name = "secondaryTransactionManager")
    public PlatformTransactionManager secondaryTransactionManager(
            @Qualifier("secondaryEntityManagerFactory") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }

}
