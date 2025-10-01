package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.ProvinciaDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.ProvinciaSimpleDTO;
import com.Egresados.backend_p.e.Entity.Provincia;
import com.Egresados.backend_p.e.Service.ProvinciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("egresados/provincia")
public class ProvinciaController {

    @Autowired
    private ProvinciaService provinciaService;

    @GetMapping
    public ResponseEntity<List<ProvinciaSimpleDTO>> getAllProvincias() {
        try {
            List<ProvinciaSimpleDTO> provinciaDTOs = provinciaService.findAll();
            return ResponseEntity.ok(provinciaDTOs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/cargar-cuba")
    public ResponseEntity<String> cargarProvinciasCuba() {
        try {
            provinciaService.guardarProvincias();
            return ResponseEntity.ok("Provincias de Cuba guardadas exitosamente");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error al guardar las provincias: " + e.getMessage());
        }
    }
}
