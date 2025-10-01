package com.Egresados.backend_p.e;

import com.Egresados.backend_p.e.Utils.LDAP.LdapAuthService;
import com.Egresados.backend_p.e.Utils.Config.SSLUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class LdapAuthServiceIntegrationTest {

    @Autowired
    private LdapAuthService ldapAuthService;

    @BeforeAll
    public static void setup() {
        // Deshabilitar SSL para las pruebas
        SSLUtils.disableSSLVerification();
        System.setProperty("com.sun.jndi.ldap.object.disableEndpointIdentification", "true");
        System.setProperty("jdk.tls.trustNameService", "true");
    }

    @Test
    public void testSuccessfulAuthentication() {
        String username = "lazaradeyanis";
        String password = "Deyanis04";

        boolean result = ldapAuthService.authenticate(username, password);
        assertTrue(result, "La autenticación debería ser exitosa");
    }

    @Test
    public void testFailedAuthentication() {
        String username = "lazaradeyanis";
        String password = "ABC";

        boolean result = ldapAuthService.authenticate(username, password);
        assertFalse(result, "La autenticación debería fallar");
    }

    @Test
    public void testInvalidUser() {
        String username = "usuario_inexistente";
        String password = "cualquier_password";

        assertThrows(RuntimeException.class, () -> {
            ldapAuthService.authenticate(username, password);
        }, "Debería lanzar excepción para usuario no encontrado");
    }
}
