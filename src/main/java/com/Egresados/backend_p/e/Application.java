package com.Egresados.backend_p.e;

import com.Egresados.backend_p.e.Utils.Config.SSLUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaRepositories(
		basePackages = {
				"com.Egresados.backend_p.e.Repository",
				"com.Egresados.backend_p.e.Utils.Trazas.Repository",
		},
		entityManagerFactoryRef = "entityManagerFactory",
		transactionManagerRef = "transactionManager"
)
@EnableScheduling
public class Application {
	private static final Logger logger = LoggerFactory.getLogger(Application.class);

	public static void main(String[] args) {
		SSLUtils.disableSSLVerification();
		System.setProperty("com.sun.jndi.ldap.object.disableEndpointIdentification", "true");
		System.setProperty("jdk.tls.trustNameService", "true");
		SpringApplication.run(Application.class, args);
	}

	@Bean
	public CommandLineRunner checkProperties(
			@Value("${limesurvey.api.url}") String apiUrl,
			@Value("${limesurvey.api.username}") String username) {
		return args -> {
			logger.info("LimeSurvey URL: {}", apiUrl);
			logger.info("LimeSurvey Usuario: {}", username);
		};
	}
}
