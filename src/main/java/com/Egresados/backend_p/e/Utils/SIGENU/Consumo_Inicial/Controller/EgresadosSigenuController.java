package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Controller;

import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.EgresadoSigenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EgresadosSigenuController {

    private final EgresadoSigenuService egresadoSigenuService;

    @PostMapping("/egresados")
    public ResponseEntity<String> importarEgresados() {
        try {
            egresadoSigenuService.importarEgresados();
            return ResponseEntity.ok("Importación de egresados completada");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error en la importación de egresados: " + e.getMessage());
        }
    }

}
