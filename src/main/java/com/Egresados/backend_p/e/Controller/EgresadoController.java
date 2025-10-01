package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.EgresadoDTO;
import com.Egresados.backend_p.e.Entity.Egresado;
import com.Egresados.backend_p.e.Service.EgresadoService;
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
@RequestMapping("egresados/egresado")
public class EgresadoController {
    private static final Logger log = LoggerFactory.getLogger(EgresadoController.class);

    @Autowired
    private EgresadoService egresadoService;
    @Autowired
    private TrazaService trazaService;

    @GetMapping
    public ResponseEntity<List<EgresadoDTO>> getAllEgresados() {
        try {
            List<EgresadoDTO> egresados = egresadoService.findAllEgresados()
                    .stream()
                    .map(egresadoService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(egresados);
        } catch (Exception e) {
            log.error("Error getting all graduates", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<EgresadoDTO>> searchEgresados(@RequestParam String ciFragment) {
        List<EgresadoDTO> results = egresadoService.findByCiContaining(ciFragment)
                .stream()
                .map(egresadoService::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @GetMapping("/{ci}")
    public ResponseEntity<EgresadoDTO> getEgresadoByCi(@PathVariable String ci) {
        return egresadoService.findByCiWithRelations(ci)
                .map(egresadoService::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveEgresado(@RequestBody EgresadoDTO egresadoDTO) {
        try {
            log.info("Recibiendo solicitud para guardar egresado: {}", egresadoDTO);

            if (egresadoDTO.getCi() == null || !egresadoDTO.getCi().matches("\\d{11}")) {
                return ResponseEntity.badRequest().body("CI inválido: debe tener 11 dígitos");
            }

            Egresado entity = egresadoService.fromDTO(egresadoDTO);
            Egresado saved = egresadoService.saveEgresado(entity);

            trazaService.registrarCreacion(trazaService.obtenerUsuarioActual(), "Egresado", saved.getCi());

            return ResponseEntity.status(HttpStatus.CREATED).body(egresadoService.toDTO(saved));
        } catch (Exception e) {
            log.error("Error al guardar egresado", e);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PutMapping("/edit/{oldci}")
    public ResponseEntity<?> updateEgresado(
            @PathVariable String oldci,
            @RequestBody EgresadoDTO egresadoDTO) {
        try {
            if (egresadoDTO.getCi() == null || !egresadoDTO.getCi().matches("\\d{11}")) {
                return ResponseEntity.badRequest().body("CI inválido");
            }

            Optional<Egresado> oldEgresado = egresadoService.getByCi(oldci);
            if (oldEgresado.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Egresado no encontrado");
            }

            Egresado updateEntity = egresadoService.fromDTO(egresadoDTO);
            Egresado updatedEgresado = egresadoService.updateEgresado(oldci, updateEntity);

            trazaService.registrarActualizacion(trazaService.obtenerUsuarioActual(), "Egresado", updatedEgresado.getCi());

            return ResponseEntity.ok(egresadoService.toDTO(updatedEgresado));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{ci}")
    public ResponseEntity<Void> deleteEgresado(@PathVariable String ci) {
        try {
            Optional<Egresado> egresado = egresadoService.getByCi(ci);
            egresadoService.deleteEgresado(ci);

            egresado.ifPresent(e ->
                    trazaService.registrarEliminacion(trazaService.obtenerUsuarioActual(), "Egresado", ci)
            );
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error al eliminar egresado: {}", e.getMessage());
            throw e;
        }
    }


}