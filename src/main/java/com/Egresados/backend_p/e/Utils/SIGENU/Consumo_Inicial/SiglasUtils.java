package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial;

import java.util.Arrays;
import java.util.stream.Collectors;

public class SiglasUtils {

    public static String generarSiglas(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "";
        }

        String nombreLimpio = nombre.replaceAll("[^a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]", "")
                .replaceAll("\\s+", " ")
                .trim();

        return Arrays.stream(nombreLimpio.split("\\s+"))
                .map(palabra -> {
                    if (palabra.length() < 3) {
                        return palabra.toUpperCase();
                    } else {
                        return palabra.substring(0, 3).toUpperCase();
                    }
                })
                .collect(Collectors.joining());
    }

}
