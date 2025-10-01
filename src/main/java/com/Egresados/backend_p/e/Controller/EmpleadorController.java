package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.EmpleadorDTO;
import com.Egresados.backend_p.e.Entity.Empleadores;
import com.Egresados.backend_p.e.Service.EmpleadorService;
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
@RequestMapping("egresados/empleador")
public class EmpleadorController {
    private static final Logger log = LoggerFactory.getLogger(EmpleadorController.class);


    @Autowired
    private EmpleadorService empleadorService;
    @Autowired
    private TrazaService trazaService;

    @GetMapping
    public ResponseEntity<List<EmpleadorDTO>> getAllEmpleadores() {
        try {
            List<EmpleadorDTO> empleadores = empleadorService.getAllEmpleadores()
                    .stream()
                    .map(empleadorService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(empleadores);
        } catch (Exception e) {
            log.error("Error getting employers", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/filtrados")
    public ResponseEntity<?> getEmpleadoresFiltrados(@RequestParam String entSiglas) {
        try {
            List<EmpleadorDTO> empleadores = empleadorService.getEmpleadoresFiltrados(entSiglas)
                    .stream()
                    .map(empleadorService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(empleadores);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveEmpleador(@RequestBody EmpleadorDTO empleadorDTO) {
        try {
            if(empleadorDTO.getEntidades() == null || empleadorDTO.getEntidades().isEmpty()) {
                return ResponseEntity.badRequest().body("Debe especificar al menos una entidad");
            }
            if (empleadorDTO.getCi() == null || !empleadorDTO.getCi().matches("\\d{11}")) {
                return ResponseEntity.badRequest().body("CI inválido");
            }

            Empleadores empleador = empleadorService.fromDTO(empleadorDTO);
            Empleadores savedEmpleador = empleadorService.saveEmpleador(empleador);

            trazaService.registrarCreacion(trazaService.obtenerUsuarioActual(), "Empleador", savedEmpleador.getCi());

            return ResponseEntity.status(HttpStatus.CREATED).body(empleadorService.toDTO(savedEmpleador));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PutMapping("/edit/{oldCI}")
    public ResponseEntity<?> updateEmpleador(
            @PathVariable String oldCI,
            @RequestBody EmpleadorDTO empleadorDTO) {
        try {
            if(empleadorDTO.getCi() == null || !empleadorDTO.getCi().matches("\\d{11}")) {
                return ResponseEntity.badRequest().body("CI inválido");
            }

            Optional<Empleadores> empleadorAntiguo = empleadorService.getEmpleadorByCi(oldCI);
            if(empleadorAntiguo.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Empleador no encontrado");
            }

            Empleadores empleador = empleadorService.fromDTO(empleadorDTO);
            Empleadores updatedEmpleador = empleadorService.updateEmpleador(oldCI, empleador);

            trazaService.registrarActualizacion(trazaService.obtenerUsuarioActual(), "Empleador", updatedEmpleador.getCi());

            return ResponseEntity.ok(empleadorService.toDTO(updatedEmpleador));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{CI}")
    public ResponseEntity<Void> deleteEmpleador(@PathVariable String CI) {
        try {
            Optional<Empleadores> empleador = empleadorService.getEmpleadorByCi(CI);
            empleadorService.deleteEmpleador(CI);

            empleador.ifPresent(e -> trazaService.registrarEliminacion(trazaService.obtenerUsuarioActual(), "Empleador", CI));

            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            throw e;
        }
    }
}