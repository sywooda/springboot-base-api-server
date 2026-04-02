package sywooda.baseapiserver.common.db.base.config;

import org.springframework.boot.health.contributor.CompositeHealthContributor;
import org.springframework.boot.health.contributor.HealthContributor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Configuration(proxyBeanMethods = false)
public class RdbmsHealthCheckConfig {

    @Bean(name = "rdbms")
    public HealthContributor rdbmsHealthContributor(Map<String, RdbmsHealthIndicator> indicators) {

        Map<String, HealthContributor> contributors = new LinkedHashMap<>();

        for (Map.Entry<String, RdbmsHealthIndicator> entry : indicators.entrySet()) {
            String nodeName = entry.getKey().replace("HealthCheck", "");
            contributors.put(nodeName, entry.getValue());
        }

        return CompositeHealthContributor.fromMap(contributors);
    }
}
