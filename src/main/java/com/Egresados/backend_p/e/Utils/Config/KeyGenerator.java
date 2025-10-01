package com.Egresados.backend_p.e.Utils.Config;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;

import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.SignatureAlgorithm;

public class KeyGenerator {
    public static void main(String[] args) {
        // Generar clave válida de 64 bytes (512 bits)
        var key = Keys.secretKeyFor(SignatureAlgorithm.HS512);
        String base64Key = Encoders.BASE64.encode(key.getEncoded());
        System.out.println("Nueva clave válida: " + base64Key);
    }
}
