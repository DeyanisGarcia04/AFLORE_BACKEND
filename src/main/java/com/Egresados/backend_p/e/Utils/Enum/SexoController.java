package com.Egresados.backend_p.e.Utils.Enum;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/egresados/sexo")
public class SexoController {

    @GetMapping
    public List<Map<String, String>> getSexo() {
        return Arrays.stream(Sexo.values())
                .map(sexo -> Map.of(
                        "value", sexo.name(),
                        "label", sexo.toString()
                ))
                .collect(Collectors.toList());
    }

}
