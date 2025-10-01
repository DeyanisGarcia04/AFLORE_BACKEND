package com.Egresados.backend_p.e.Utils.Enum;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/egresados/expLab")
public class ExperienciaLaboralController {

    public record ExperienciaLaboralDTO(
            String clave,
            String rangoNumerico
    ) {}

    @GetMapping
    public List<Map<String, String>> getExpLab() {
        return Arrays.stream(ExperienciaLaboral.values())
                .map(exp -> Map.of(
                        "value", exp.name(),
                        "label", obtenerRangoNumerico(exp)
                ))
                .collect(Collectors.toList());
    }

    private String obtenerRangoNumerico(ExperienciaLaboral experiencia) {
        return switch (experiencia) {
            case UNO_A_CINCO -> "1-5 años";
            case SEIS_A_DIEZ -> "6-10 años";
            case ONCE_A_QUINCE -> "11-15 años";
            case DIECISEIS_A_VEINTE -> "16-20 años";
            case MAS_DE_VEINTE -> "20+ años";
        };
    }

}
