package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.MunicipioDTO;
import com.Egresados.backend_p.e.Entity.Municipio;
import com.Egresados.backend_p.e.Service.MunicipioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("egresados/municipio")
public class MunicipioController {

    @Autowired
    private MunicipioService municipioService;

    @GetMapping("/filtradas")
    public ResponseEntity<?> getMunicipiosFiltrados(
            @RequestParam Long provinciaId) {
        try {
            List<MunicipioDTO> municipios = municipioService.getMunicipiosFiltrados(provinciaId);
            return ResponseEntity.ok(municipios);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/cargar-cuba")
    public ResponseEntity<String> cargarMunicipiosCuba() {
        try {
            municipioService.guardarMunicipios();
            return ResponseEntity.ok("Municipios de Cuba guardados exitosamente");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error al guardar los municipios: " + e.getMessage());
        }
    }


}
