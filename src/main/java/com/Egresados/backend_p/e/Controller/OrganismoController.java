package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.OrganismoDTO;
import com.Egresados.backend_p.e.Entity.Organismo;
import com.Egresados.backend_p.e.Service.OrganismoService;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("egresados/organismo")
public class OrganismoController {

    @Autowired
    private OrganismoService organismoService;
    @Autowired
    private TrazaService trazaService;

    @GetMapping
    public ResponseEntity<List<OrganismoDTO>> getAllOrganismos() {
        try {
            List<OrganismoDTO> organismos = organismoService.getAllOrganismos()
                    .stream()
                    .map(organismoService::toDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(organismos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveOrganismo(@RequestBody OrganismoDTO organismoDTO) {
        try {
            Organismo organismo = organismoService.fromDTO(organismoDTO);
            Organismo savedOrganismo = organismoService.saveOrganismo(organismo);

            trazaService.registrarCreacion(
                    trazaService.obtenerUsuarioActual(),
                    "Organismo",
                    savedOrganismo.getSiglas()
            );

            return ResponseEntity.ok(organismoService.toDTO(savedOrganismo));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Error al guardar el organismo: " + e.getMessage());
        }
    }

    @PutMapping("/edit/{oldSiglas}")
    public ResponseEntity<?> updateOrganismo(
            @PathVariable String oldSiglas,
            @RequestBody OrganismoDTO updateOrganismoDTO) {
        try {
            Optional<Organismo> organismoAntiguo = organismoService.getOrganismoBySiglas(oldSiglas);
            if (organismoAntiguo.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            Organismo updateOrganismo = organismoService.fromDTO(updateOrganismoDTO);
            Organismo updatedOrganismo = organismoService.updateOrganismo(oldSiglas, updateOrganismo);

            trazaService.registrarActualizacion(
                    trazaService.obtenerUsuarioActual(),
                    "Organismo",
                    updatedOrganismo.getSiglas()
            );

            return ResponseEntity.ok(organismoService.toDTO(updatedOrganismo));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno: " + e.getMessage());
        }
    }

    @DeleteMapping("/delete/{siglas}")
    public ResponseEntity<Void> deleteOrganismo(@PathVariable String siglas) {
        try {
            Optional<Organismo> organismo = organismoService.getOrganismoBySiglas(siglas);
            organismoService.deleteOrganismo(siglas);

            organismo.ifPresent(o -> trazaService.registrarEliminacion(
                    trazaService.obtenerUsuarioActual(),
                    "Organismo",
                    siglas
            ));

            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
