package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.FacultadDTO;
import com.Egresados.backend_p.e.Entity.Facultad;
import com.Egresados.backend_p.e.Service.FacultadService;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("egresados/facultad")
public class FacultadController {

    @Autowired
    private FacultadService facultadService;
    @Autowired
    private TrazaService trazaService;

    @GetMapping
    public ResponseEntity<List<FacultadDTO>> getAllFacultadesList() {
        try {
            List<FacultadDTO> facultades = facultadService.getAllFacultadList();
            return ResponseEntity.ok(facultades);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveFacultad(@RequestBody FacultadDTO facultadDTO) {
        try {
            Facultad facultad = facultadService.fromDTO(facultadDTO);
            Facultad facultadSaved = facultadService.saveFacultad(facultad);

            trazaService.registrarCreacion(
                    trazaService.obtenerUsuarioActual(),
                    "Facultad",
                    facultadSaved.getId()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(facultadService.toDTO(facultadSaved));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Error al generar ID único");
        }
    }

    @PutMapping("/edit")
    public ResponseEntity<?> updateFacultad(@RequestBody FacultadDTO facultadDTO) {
        try {
            Optional<Facultad> facultadExistente = facultadService.getFacultadById(facultadDTO.getId());
            if (!facultadExistente.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            Facultad facultadToUpdate = facultadService.fromDTO(facultadDTO);
            Facultad updatedFacultad = facultadService.updateFacultad(facultadToUpdate);

            trazaService.registrarActualizacion(
                    trazaService.obtenerUsuarioActual(),
                    "Facultad",
                    updatedFacultad.getId()
            );

            return ResponseEntity.ok(facultadService.toDTO(updatedFacultad));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno");
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteFacultad(@PathVariable String id) {
        try {
            Optional<Facultad> facultad = facultadService.getFacultadById(id);
            facultadService.deleteFacultad(id);

            if (facultad.isPresent()) {
                trazaService.registrarEliminacion(
                        trazaService.obtenerUsuarioActual(),
                        "Facultad",
                        id
                );
            }

            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            throw e;
        }
    }

}
