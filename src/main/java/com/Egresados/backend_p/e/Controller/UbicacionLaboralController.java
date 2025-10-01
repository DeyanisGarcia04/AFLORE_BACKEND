package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.UbicacionLaboralDTO;
import com.Egresados.backend_p.e.Entity.UbicacionLaboral;
import com.Egresados.backend_p.e.Service.UbicacionLaboralService;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import com.Egresados.backend_p.e.Utils.UbicacionLaboralCreateDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("egresados/UL")
public class UbicacionLaboralController {

    @Autowired
    private UbicacionLaboralService ubicacionLaboralService;
    @Autowired
    private TrazaService trazaService;

    @GetMapping
    public ResponseEntity<?> getUbicacionLaboralEgresado(@RequestParam String ciEgresado) {
        try {
            List<UbicacionLaboral> ubicacionLaborals = ubicacionLaboralService.getUbicaionLaboralEgresado(ciEgresado);
            List<UbicacionLaboralDTO> dtos = ubicacionLaborals.stream()
                    .map(ubicacionLaboralService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveUbicacionLaboral(@RequestBody UbicacionLaboralCreateDTO dto) {
        try {
            UbicacionLaboral saved = ubicacionLaboralService.saveUbicacionLaboral(dto);
            return new ResponseEntity<>(ubicacionLaboralService.toDTO(saved), HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/edit")
    public ResponseEntity<?> updateUbicacionLaboral(@RequestBody UbicacionLaboralDTO dto) {
        try {
            if (dto.getId() == null) {
                return ResponseEntity.badRequest().body("ID de Ubicacion Laboral es obligatorio");
            }
            if (dto.getEgresado() == null || dto.getEntidad() == null) {
                return ResponseEntity.badRequest().body("Egresado y Entidad son obligatorios");
            }

            UbicacionLaboral entity = ubicacionLaboralService.fromDTO(dto);
            UbicacionLaboral result = ubicacionLaboralService.updateUbicacionLaboral(entity);

            trazaService.registrarActualizacion(
                    trazaService.obtenerUsuarioActual(),
                    "Ubicacion Laboral",
                    result.getEgresado().getCi()
            );

            return ResponseEntity.ok(ubicacionLaboralService.toDTO(result));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteUbicacionLaboral(@PathVariable Long id) {
        try {
            Optional<UbicacionLaboral> ulOpt = ubicacionLaboralService.getULbyId(id);

            if (ulOpt.isPresent()) {
                String ciEgresado = ulOpt.get().getEgresado().getCi();
                ubicacionLaboralService.deleteUbicacionLaboral(id);

                trazaService.registrarEliminacion(
                        trazaService.obtenerUsuarioActual(),
                        "Ubicacion Laboral",
                        ciEgresado
                );
            }

            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}