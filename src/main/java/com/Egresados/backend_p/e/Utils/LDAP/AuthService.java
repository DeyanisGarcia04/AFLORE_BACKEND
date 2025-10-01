package com.Egresados.backend_p.e.Utils.LDAP;

import com.Egresados.backend_p.e.Entity.Usuario;
import com.Egresados.backend_p.e.Repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final UsuarioRepository usuarioRepository;
    private final LdapAuthService ldapAuthService;

    public AuthService(UsuarioRepository usuarioRepository,
                       LdapAuthService ldapAuthService) {
        this.usuarioRepository = usuarioRepository;
        this.ldapAuthService = ldapAuthService;
    }

    public Usuario authenticate(String username, String password) {
        logger.info("Intentando autenticar usuario: {}", username);

        Usuario usuario = usuarioRepository.findById(username)
                .orElseThrow(() -> {
                    logger.warn("Usuario no registrado: {}", username);
                    return new RuntimeException("Usuario no registrado");
                });

        /*boolean isAuthenticated = ldapAuthService.authenticate(username, password);

        if (!isAuthenticated) {
            logger.warn("Credenciales inválidas para usuario: {}", username);
            throw new RuntimeException("Credenciales inválidas");
        }*/

        List<GrantedAuthority> authorities = usuario.getAuthorities().stream()
                .map(ga -> {
                    String authority = ga.getAuthority();
                    return authority.startsWith("ROLE_") ?
                            new SimpleGrantedAuthority(authority) :
                            new SimpleGrantedAuthority("ROLE_" + authority);
                })
                .collect(Collectors.toList());

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                usuario,
                null,
                authorities
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        return usuario;
    }
}
