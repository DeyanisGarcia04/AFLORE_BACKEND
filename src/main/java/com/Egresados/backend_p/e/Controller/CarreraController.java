package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.CarreraDTO;
import com.Egresados.backend_p.e.Service.CarreraService;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/egresados/carrera")
public class CarreraController {
    private static final Logger logger = LoggerFactory.getLogger(CarreraController.class);

    @Autowired
    private CarreraService carreraService;
    @Autowired
    private HttpServletRequest request;
    private TrazaService trazaService;

    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    @GetMapping
    public ResponseEntity<List<CarreraDTO>> getAllCarreras() {
        return ResponseEntity.ok(carreraService.getAllCarreras());
    }

    @GetMapping("/by-facultad/{facultadId}")
    public ResponseEntity<List<CarreraDTO>> getCarrerasByFacultad(@PathVariable String facultadId) {
        return ResponseEntity.ok(carreraService.getCarrerasByFacultadWithoutRecursion(facultadId));
    }

    @PostMapping("/save")
    public ResponseEntity<CarreraDTO> saveCarrera(@RequestBody CarreraDTO carreraDTO) {
        try {
            CarreraDTO savedCarrera = carreraService.saveCarrera(carreraDTO);
            trazaService.registrarCreacion(trazaService.obtenerUsuarioActual(), "Carrera", savedCarrera.getId());
            return ResponseEntity.ok(savedCarrera);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<CarreraDTO> updateCarrera(
            @PathVariable String id,
            @RequestBody CarreraDTO updateCarrera) {
        try {
            CarreraDTO updatedCarrera = carreraService.updateCarrera(id, updateCarrera);
            trazaService.registrarActualizacion(trazaService.obtenerUsuarioActual(), "Carrera", id);
            return ResponseEntity.ok(updatedCarrera);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCarrera(@PathVariable String id) {
        try {
            carreraService.deleteCarrera(id);
            trazaService.registrarEliminacion(trazaService.obtenerUsuarioActual(), "Carrera", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

