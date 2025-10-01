package com.Egresados.backend_p.e.Utils.LDAP;

import com.Egresados.backend_p.e.Utils.Config.JwtUtil;
import com.Egresados.backend_p.e.Utils.Trazas.Entity.TrazaSesion;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.Collection;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private TrazaService trazaService;

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException, java.io.IOException {
        String path = request.getServletPath();
        if (path.startsWith("/auth/login") ||
                path.startsWith("/auth/visitante") ||
                path.startsWith("/auth/logout") ||
                path.startsWith("/auth/token-expired") ||
                path.startsWith("/auth/check-token")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = extractToken(request);

            if (token != null) {
                System.out.println("Token recibido: " + token);

                if (jwtUtil.validateToken(token)) {
                    String username = jwtUtil.getUsernameFromToken(token);
                    Collection<? extends GrantedAuthority> authorities = jwtUtil.getAuthoritiesFromToken(token);

                    System.out.println("Usuario autenticado: " + username);
                    System.out.println("Autoridades: " + authorities);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(username, null, authorities);

                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    System.out.println("Token inválido o expirado");
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o expirado");
                    return;
                }
            }
        } catch (ExpiredJwtException ex) {
            String username = ex.getClaims().getSubject();
            trazaService.registrarTokenExpirado(username, request);

            System.out.println("Token expirado: " + ex.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expirado");
            return;
        } catch (Exception e) {
            trazaService.registrarErrorAutenticacion(
                    "unknown",
                    e.getMessage(),
                    request
            );

            System.out.println("Error en autenticación: " + e.getMessage());
            logger.error("Error en autenticación", e);
        }
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
