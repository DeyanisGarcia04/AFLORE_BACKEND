package com.Egresados.backend_p.e.Utils.SIGENU;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Configuration
public class RestTemplateConfig {
    @Value("${sigenu.api.username}")
    private String username;

    @Value("${sigenu.api.password}")
    private String password;

    @Bean
    public RestTemplate restTemplate() {
        RestTemplate restTemplate = new RestTemplate();

        // Crear interceptor de autenticación básica
        ClientHttpRequestInterceptor authInterceptor =
                new BasicAuthenticationInterceptor(username, password);

        // Establecer el interceptor en el RestTemplate
        restTemplate.setInterceptors(Collections.singletonList(authInterceptor));

        return restTemplate;
    }

}
