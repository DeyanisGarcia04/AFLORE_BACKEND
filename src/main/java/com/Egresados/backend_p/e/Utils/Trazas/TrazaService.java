package com.Egresados.backend_p.e.Utils.Trazas;

import com.Egresados.backend_p.e.Utils.Trazas.Entity.TrazaOperacion;
import com.Egresados.backend_p.e.Utils.Trazas.Entity.TrazaSesion;
import com.Egresados.backend_p.e.Utils.Trazas.Repository.TrazaOperacionRepository;
import com.Egresados.backend_p.e.Utils.Trazas.Repository.TrazaSesionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TrazaService {
    private static final Logger logger = LoggerFactory.getLogger(TrazaService.class);

    private final TrazaSesionRepository sesionRepository;
    private final TrazaOperacionRepository operacionRepository;
    private final HttpServletRequest request;

    public TrazaService(TrazaSesionRepository sesionRepository,
                        TrazaOperacionRepository operacionRepository,
                        HttpServletRequest request) {
        this.sesionRepository = sesionRepository;
        this.operacionRepository = operacionRepository;
        this.request = request;
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();
    static {
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        objectMapper.configure(SerializationFeature.INDENT_OUTPUT, true);
    }

    //Trazas de sesion

    public void registrarEvento(String username, String tipoEvento, String detalles) {
        TrazaSesion traza = new TrazaSesion(username, tipoEvento, detalles);
        sesionRepository.save(traza);
    }

    public void registrarLoginExitoso(String username, HttpServletRequest request) {
        String detalles = "Login exitoso desde IP: " + request.getRemoteAddr();
        registrarEvento(username, "LOGIN", detalles);
    }

    public void registrarLoginFallido(String username, HttpServletRequest request) {
        String detalles = "Intento fallido desde IP: " + request.getRemoteAddr();
        registrarEvento(username, "LOGIN_FAILED", detalles);
    }

    public void registrarLogout(String username, HttpServletRequest request) {
        String ip = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        String detalles = String.format("Logout desde IP: %s, User-Agent: %s", ip, userAgent);

        logger.info("Registrando logout - Usuario: {}, IP: {}", username, ip);

        try {
            TrazaSesion traza = new TrazaSesion(username, "LOGOUT", detalles);
            sesionRepository.save(traza);
            logger.info("Traza de logout guardada exitosamente para usuario: {}", username);
        } catch (Exception e) {
            logger.error("Error al guardar traza de logout: {}", e.getMessage());
            throw new RuntimeException("Error guardando traza de logout", e);
        }
    }

    public void registrarGuestLogin(HttpServletRequest request) {
        String detalles = "Login de visitante desde IP: " + request.getRemoteAddr();
        registrarEvento("visitante", "GUEST_LOGIN", detalles);
    }

    public void registrarTokenExpirado(String username, HttpServletRequest request) {
        String ip = getClientIp(request);
        String detalles = "Token expirado - IP: " + ip;

        logger.info("Registrando token expirado - Usuario: {}, IP: {}", username, ip);

        TrazaSesion traza = new TrazaSesion();
        traza.setUsername(username != null ? username : "unknown");
        traza.setTipoEvento("TOKEN_EXPIRED");
        traza.setDetalles(detalles);
        traza.setFechaHora(LocalDateTime.now());

        try {
            sesionRepository.save(traza);
            logger.info("Traza de token expirado guardada");
        } catch (Exception e) {
            logger.error("Error guardando traza de token expirado: {}", e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    public String obtenerUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "SISTEMA";
    }

    public void registrarErrorAutenticacion(String username, String error, HttpServletRequest request) {
        String detalles = "Error de autenticación: " + error + " desde IP: " + request.getRemoteAddr();
        registrarEvento(username, "AUTH_ERROR", detalles);
    }

    //Traza de operaciones

    public void registrarAsignacionRolUsuario(String usuario, String entidad, String identificador) {
        registrarOperacion(usuario, "ASIGNAR ROL", entidad, identificador);
    }

    public void registrarCreacion(String usuario, String entidad, String identificador) {
        registrarOperacion(usuario, "CREATE", entidad, identificador);
    }

    public void registrarActualizacion(String usuario, String entidad, String identificador) {
        registrarOperacion(usuario, "UPDATE", entidad, identificador);
    }

    public void registrarEliminacion(String usuario, String entidad, String identificador) {
        registrarOperacion(usuario, "DELETE", entidad, identificador);
    }

    private void registrarOperacion(String usuario, String tipoOperacion, String entidad,
                                    String identificador) {
        try {
            TrazaOperacion traza = new TrazaOperacion();
            traza.setUsuario(usuario);
            traza.setTipoOperacion(tipoOperacion);
            traza.setEntidadAfectada(entidad);
            traza.setIdentificadorEntidad(identificador);
            traza.setFechaHora(LocalDateTime.now());
            traza.setIpOrigen(getClientIp(request));

            operacionRepository.save(traza);
            logger.info("Traza de operación registrada: {} - {} - {}", usuario, tipoOperacion, entidad);
        } catch (Exception e) {
            logger.error("Error al registrar traza de operación: {}", e.getMessage());
        }
    }


}
