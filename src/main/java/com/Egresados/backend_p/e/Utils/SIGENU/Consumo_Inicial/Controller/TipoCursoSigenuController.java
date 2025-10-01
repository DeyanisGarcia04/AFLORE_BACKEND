package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Controller;

import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.TipoCursoSigenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TipoCursoSigenuController {

    private final TipoCursoSigenuService tipoCursoSigenuService;

    @PostMapping("/tipoCurso")
    public ResponseEntity<String> importarTiposCurso() {
        try {
            tipoCursoSigenuService.importarTiposCurso();
            return ResponseEntity.ok("Importación de tipos de curso completada");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error en la importación de tipos de curso: " + e.getMessage());
        }
    }

}
