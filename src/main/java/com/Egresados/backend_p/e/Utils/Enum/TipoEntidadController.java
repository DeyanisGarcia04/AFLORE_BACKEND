package com.Egresados.backend_p.e.Utils.Enum;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/egresados/tipEnt")
public class TipoEntidadController {

    @GetMapping
    public List<Map<String, String>> getTipEnt() {
        return Arrays.stream(TipoEntidad.values())
                .map(tipo -> Map.of(
                        "value", tipo.name(),
                        "label", tipo.toString()
                ))
                .collect(Collectors.toList());
    }

}
