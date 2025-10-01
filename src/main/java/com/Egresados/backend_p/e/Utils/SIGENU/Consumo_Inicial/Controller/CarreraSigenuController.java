package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Controller;

import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.CarreraSigenuService;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.FacultadSigenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CarreraSigenuController {

    private final CarreraSigenuService carreraImportService;

    @PostMapping("/carreras")
    public ResponseEntity<String> importarCarreras() {
        try {
            carreraImportService.importarCarreras();
            return ResponseEntity.ok("Importación de carreras completada");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error en la importación de carreras: " + e.getMessage());
        }
    }


}
