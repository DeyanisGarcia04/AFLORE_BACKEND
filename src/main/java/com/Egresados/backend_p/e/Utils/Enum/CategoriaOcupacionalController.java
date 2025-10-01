package com.Egresados.backend_p.e.Utils.Enum;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/egresados/catgOcup")
public class CategoriaOcupacionalController {

    @GetMapping
    public List<Map<String, String>> getCatgOcup() {
        return Arrays.stream(CategoriaOcupacional.values())
                .map(cat -> Map.of(
                        "value", cat.name(),
                        "label", cat.toString()
                ))
                .collect(Collectors.toList());
    }
}
