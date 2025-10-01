package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Controller;

import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.FacultadSigenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FacultadSigenuController {

    @Autowired
    private FacultadSigenuService importService;

    @PostMapping("/facultades")
    public ResponseEntity<String> importarFacultades() {
        try {
            importService.importarFacultades();
            return ResponseEntity.ok("Importación completada");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error en la importación: " + e.getMessage());
        }
    }

}
