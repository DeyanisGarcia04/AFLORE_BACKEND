package com.Egresados.backend_p.e.Utils.Encuestas;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SurveyController {
    private static final Logger log = LoggerFactory.getLogger(SurveyController.class);

    @Autowired
    private LimeSurveyService surveyService;

    @PostMapping("/import")
    public ResponseEntity<String> importSurveys() {
        try {
            log.info("Starting manual survey import");
            surveyService.importAllSurveys();
            return ResponseEntity.ok("Todas las encuestas importadas exitosamente!");
        } catch (Exception e) {
            log.error("Error al importar todas las encuestas", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al importar encuestas: " + e.getMessage());
        }
    }
}
