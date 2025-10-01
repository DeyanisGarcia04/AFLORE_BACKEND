package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.EgresadoReporteDTO;
import com.Egresados.backend_p.e.DTO.EntidadReporteDTO;
import com.Egresados.backend_p.e.DTO.UbicacionLaboralReporteDTO;
import com.Egresados.backend_p.e.Service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/egresados/reporte")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/top10-entidades-egresados")
    public ResponseEntity<List<EntidadReporteDTO>> getTop10EntidadesByEgresados() {
        return ResponseEntity.ok(reporteService.getTop10EntidadesByEgresados());
    }

    @GetMapping("/all-entidades-egresados")
    public ResponseEntity<List<EntidadReporteDTO>> getAllEntidadesWithEgresadosCount() {
        return ResponseEntity.ok(reporteService.getAllEntidadesWithEgresadosCount());
    }

    @GetMapping("/egresados-por-year-carrera")
    public ResponseEntity<List<EgresadoReporteDTO>> getEgresadosPorYearAndCarrera(
            @RequestParam int año,
            @RequestParam String carreraSiglas
    ) {
        return ResponseEntity.ok(reporteService.getEgresadosPorYearYCarrera(año, carreraSiglas));
    }

    @GetMapping("/ubicaciones-laborales-egresado")
    public ResponseEntity<List<UbicacionLaboralReporteDTO>> getUbicacionesLaboralesByEgresado(
            @RequestParam String ci) {
        return ResponseEntity.ok(reporteService.getUbicacionesLaboralesByEgresado(ci));
    }

}