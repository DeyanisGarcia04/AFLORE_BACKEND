package com.Egresados.backend_p.e.Utils.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.Egresados.backend_p.e.Utils.Encuestas.Repository",
        entityManagerFactoryRef = "limesurveyEntityManagerFactory",
        transactionManagerRef = "limesurveyTransactionManager"
)
public class LimeSurveyJpaConfig {
}
