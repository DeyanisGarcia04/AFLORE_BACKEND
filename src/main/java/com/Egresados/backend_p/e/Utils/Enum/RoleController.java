package com.Egresados.backend_p.e.Utils.Enum;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/egresados/roles")
public class RoleController {

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<Map<String, String>> getAvailableRoles() {
        return Arrays.stream(Roles.values())
                .map(role -> {
                    Map<String, String> roleMap = new HashMap<>();
                    roleMap.put("value", role.name());
                    roleMap.put("label", role.name().replace("ROLE_", ""));
                    return roleMap;
                })
                .collect(Collectors.toList());
    }
}
