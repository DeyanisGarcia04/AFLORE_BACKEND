package com.Egresados.backend_p.e.Utils.LDAP;

import com.Egresados.backend_p.e.Entity.Usuario;
import com.Egresados.backend_p.e.Utils.Config.JwtUtil;
import com.Egresados.backend_p.e.Utils.Enum.Roles;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.GrantedAuthority;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;
    @Autowired
    private TrazaService trazaService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        try {
            Usuario usuario = authService.authenticate(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
            );

            String token = jwtUtil.generateToken(loginRequest.getUsername(), usuario.getAuthorities());

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("usuario", usuario);
            response.put("roles", usuario.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList()));

            // Agregar facultad si existe
            if(usuario.getFacultad() != null) {
                response.put("facultad", usuario.getFacultad().getSiglas());
            }

            trazaService.registrarLoginExitoso(loginRequest.getUsername(), request);

            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(response); // Devuelve el objeto completo
        }   catch (BadCredentialsException e) {
            trazaService.registrarLoginFallido(loginRequest.getUsername(), request);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        } catch (AuthenticationServiceException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error del sistema"));
        } catch (Exception e) {
            trazaService.registrarErrorAutenticacion(loginRequest.getUsername(), e.getMessage(), request);
            logger.error("Error inesperado: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno del servidor"));
        }
    }

    @PostMapping("/visitante")
    public ResponseEntity<?> loginAsGuest(HttpServletRequest request) {
        try {
            // Crear autoridades
            List<GrantedAuthority> authorities = Collections.singletonList(
                    new SimpleGrantedAuthority(Roles.ROLE_VISITANTE.name())
            );

            // Generar token
            String token = jwtUtil.generateToken("visitante", authorities);

            // Respuesta detallada
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("roles", Collections.singletonList(Roles.ROLE_VISITANTE.name()));
            response.put("isGuest", true);
            response.put("message", "Sesión de visitante iniciada");

            // Log para depuración
            logger.info("Sesión de visitante iniciada. Token generado: " + token);

            trazaService.registrarGuestLogin(request);

            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(response);
        } catch (Exception e) {
            trazaService.registrarErrorAutenticacion("visitante", e.getMessage(), request);

            logger.error("Error en login de visitante: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno del servidor"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        logger.info("===== SOLICITUD DE LOGOUT RECIBIDA =====");

        String token = extractToken(request);
        if (token == null) {
            token = request.getParameter("token");
        }

        if (token != null) {
            logger.info("Token recibido: {}", token);
            try {
                String username = jwtUtil.getUsernameFromToken(token);
                logger.info("Usuario: {}", username);
                trazaService.registrarLogout(username, request);
                return ResponseEntity.ok().body(Map.of("message", "Sesión cerrada"));
            } catch (ExpiredJwtException ex) {
                String username = ex.getClaims().getSubject();
                logger.info("Token expirado, pero usuario: {}", username);
                trazaService.registrarLogout(username, request);
                return ResponseEntity.ok().body(Map.of("message", "Sesión cerrada"));
            } catch (Exception e) {
                logger.error("Error procesando token: {}", e.getMessage());
                return ResponseEntity.status(500).body(Map.of("error", "Error interno"));
            }
        } else {
            logger.warn("No se recibió token en la solicitud de logout");
            return ResponseEntity.badRequest().body(Map.of("error", "Token no proporcionado"));
        }
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    @PostMapping("/token-expired")
    public ResponseEntity<?> tokenExpired(HttpServletRequest request) {
        String token = extractToken(request);

        if (token != null) {
            try {
                Claims claims = jwtUtil.extractAllClaims(token);
                String username = claims.getSubject();
                trazaService.registrarTokenExpirado(username, request);
                logger.info("Token expirado registrado para: {}", username);
            } catch (ExpiredJwtException ex) {
                String username = ex.getClaims().getSubject();
                trazaService.registrarTokenExpirado(username, request);
                logger.info("Token expirado registrado (via exception): {}", username);
            } catch (Exception e) {
                logger.error("Error registrando token expirado: {}", e.getMessage());
            }
        } else {
            logger.warn("Solicitud token-expired sin token válido");
        }

        return ResponseEntity.ok().build();
    }

    @PostMapping("/check-token")
    public ResponseEntity<?> checkTokenValidity(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        if (jwtUtil.validateToken(token)) {
            return ResponseEntity.ok().body(Map.of("valid", true));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false));
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}