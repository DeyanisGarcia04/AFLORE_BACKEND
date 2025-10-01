package com.Egresados.backend_p.e.Utils.Enum;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/egresados/nivEsc")
public class NivelEscolarController {

    @GetMapping
    public List<Map<String, String>> getNivEsc() {
        return Arrays.stream(NivelEscolar.values())
                .map(nivel -> Map.of(
                        "value", nivel.name(),
                        "label", nivel.toString()
                ))
                .collect(Collectors.toList());
    }

}
