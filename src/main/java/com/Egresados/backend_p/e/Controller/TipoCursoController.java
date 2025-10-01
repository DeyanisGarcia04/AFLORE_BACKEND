package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.SimpleDTO.TipoCursoSimpleDTO;
import com.Egresados.backend_p.e.Entity.TipoCurso;
import com.Egresados.backend_p.e.Service.TipoCursoService;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("egresados/TC")
public class TipoCursoController {

    @Autowired
    private TipoCursoService tipoCursoService;
    @Autowired
    private TrazaService trazaService;

    @GetMapping
    public ResponseEntity<List<TipoCursoSimpleDTO>> getAllTC() {
        try {
            return ResponseEntity.ok(tipoCursoService.getAllTCList());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoCursoSimpleDTO> getTCbyId(@PathVariable String id) {
        Optional<TipoCursoSimpleDTO> tipoCursoDTO = tipoCursoService.getTCbyIdDTO(id);
        return tipoCursoDTO.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveTC(@RequestBody TipoCursoSimpleDTO tipoCursoDTO) {
        try {
            TipoCurso tipoCurso = tipoCursoService.fromSimpleDTO(tipoCursoDTO);
            TipoCurso saved = tipoCursoService.saveTC(tipoCurso);

            trazaService.registrarCreacion(
                    trazaService.obtenerUsuarioActual(),
                    "Tipo de Curso",
                    saved.getId()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(tipoCursoService.toSimpleDTO(saved));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<?> updateTC(
            @PathVariable String id,
            @RequestBody TipoCursoSimpleDTO tipoCursoDTO
    ) {
        try {
            TipoCurso tipoCursoToUpdate = tipoCursoService.fromSimpleDTO(tipoCursoDTO);
            TipoCurso updated = tipoCursoService.updateTC(id, tipoCursoToUpdate);

            trazaService.registrarActualizacion(
                    trazaService.obtenerUsuarioActual(),
                    "Tipo de curso",
                    updated.getId()
            );

            return ResponseEntity.ok(tipoCursoService.toSimpleDTO(updated));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteTC(@PathVariable String id) {
        try {
            Optional<TipoCurso> tc = tipoCursoService.getTCbyId(id);
            tipoCursoService.deleteTC(id);

            if (tc.isPresent()) {
                trazaService.registrarEliminacion(
                        trazaService.obtenerUsuarioActual(),
                        "Tipo de curso",
                        id
                );
            }

            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            throw e;
        }
    }
}

