package com.Egresados.backend_p.e.Utils.Config;

import com.Egresados.backend_p.e.Utils.LDAP.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtUtil jwtUtil;

    public SecurityConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.POST, "/auth/logout"
                        ).permitAll()
                        .requestMatchers(
                                "/auth/login",
                                "/auth/visitante",
                                "/auth/check-token",
                                "/auth/token-expired",
                                "/auth/logout",
                                "/traza/sesion",
                                "/import",
                                "/facultades",
                                "/carreras",
                                "/tipoCurso",
                                "/egresados"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,"/egresados/municipio/cargar-cuba").permitAll()
                        .requestMatchers(HttpMethod.POST,"/egresados/provincia/cargar-cuba").permitAll()
                        .requestMatchers(HttpMethod.GET, "/egresados/carrera")
                        .hasAnyAuthority("ROLE_VISITANTE", "ROLE_SECRETARIA", "ROLE_ADMINISTRADOR")
                        .requestMatchers("/egresados/reporte")
                        .hasAnyAuthority("ROLE_VISITANTE", "ROLE_SECRETARIA", "ROLE_ADMINISTRADOR")
                        .requestMatchers(
                                "/egresados/egresado",
                                "/egresados/empleador",
                                "/egresados/entidad",
                                "/egresados/municipio",
                                "/egresados/organismo",
                                "/egresados/provincia",
                                "/egresados/TC",
                                "/egresados/UL",
                                "/egresados/expLab",
                                "/egresados/catgOcup",
                                "/egresados/nivEsc",
                                "/egresados/sexo",
                                "/egresados/tipEnt"
                        ).hasAnyAuthority("ROLE_SECRETARIA", "ROLE_ADMINISTRADOR")
                        .requestMatchers(
                                "/egresados/facultad",
                                "/egresados/usuario",
                                "/egresados/roles"
                        ).hasAuthority("ROLE_ADMINISTRADOR")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.addAllowedHeader("Authorization");
        config.setExposedHeaders(List.of("Authorization"));
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
