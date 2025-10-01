package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.EntidadDTO;
import com.Egresados.backend_p.e.Entity.Entidades;
import com.Egresados.backend_p.e.Service.EntidadService;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("egresados/entidad")
public class EntidadController {
    private static final Logger log = LoggerFactory.getLogger(EntidadController.class);

    @Autowired
    private EntidadService entidadService;
    @Autowired
    private TrazaService trazaService;

    @GetMapping
    public ResponseEntity<List<EntidadDTO>> getAllEntidades() {
        try {
            List<EntidadDTO> entidades = entidadService.getAllEntidades()
                    .stream()
                    .map(entidadService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(entidades);
        } catch (Exception e) {
            log.error("Error getting entities", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/filtradas")
    public ResponseEntity<?> getEntidadesFiltradas(
            @RequestParam String organismo, @RequestParam String tipo) {
        try {
            List<EntidadDTO> entidades = entidadService.getEntidadesFiltradas(organismo, tipo)
                    .stream()
                    .map(entidadService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(entidades);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{siglas}")
    public ResponseEntity<EntidadDTO> getEntidadBySiglas(@PathVariable String siglas) {
        return entidadService.getEntidadBySiglas(siglas)
                .map(entidadService::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveEntidad(@RequestBody EntidadDTO entidadDTO) {
        try {
            if(entidadDTO.getOrganismo() == null || entidadDTO.getOrganismo().getSiglas() == null) {
                return ResponseEntity.badRequest().body("Organismo no especificado");
            }
            Entidades entidad = entidadService.fromDTO(entidadDTO);
            Entidades savedEntidad = entidadService.saveEntidad(entidad);

            trazaService.registrarCreacion(
                    trazaService.obtenerUsuarioActual(),
                    "Entidad",
                    savedEntidad.getSiglas()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(entidadService.toDTO(savedEntidad));
        }catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PutMapping("/edit/{oldSiglas}")
    public ResponseEntity<?> updateEntidad(
            @PathVariable String oldSiglas,
            @RequestBody EntidadDTO entidadDTO) {
        try {
            Optional<Entidades> entidadAntigua = entidadService.getEntidadBySiglas(oldSiglas);
            if (entidadAntigua.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Entidad no encontrada");
            }
            Entidades updatedEntidad = entidadService.updateEntidad(oldSiglas, entidadService.fromDTO(entidadDTO));

            trazaService.registrarActualizacion(
                    trazaService.obtenerUsuarioActual(),
                    "Entidades",
                    updatedEntidad.getSiglas()
            );

            return ResponseEntity.ok(entidadService.toDTO(updatedEntidad));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{siglas}")
    public ResponseEntity<Void> deleteEntidad(@PathVariable String siglas) {
        try {
            Optional<Entidades> entidad = entidadService.getEntidadBySiglas(siglas);
            entidadService.deleteEntidad(siglas);

            entidad.ifPresent(e ->
                    trazaService.registrarEliminacion(
                            trazaService.obtenerUsuarioActual(),
                            "Entidad",
                            siglas
                    ));

            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            throw e;
        }
    }

}
