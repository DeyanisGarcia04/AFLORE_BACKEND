package com.Egresados.backend_p.e.Utils.SIGENU;

import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.CarreraSigenuService;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.EgresadoSigenuService;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.FacultadSigenuService;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service.TipoCursoSigenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SigenuAnualImportService {

    private final FacultadSigenuService facultadSigenuService;
    private final TipoCursoSigenuService tipoCursoSigenuService;
    private final CarreraSigenuService carreraSigenuService;
    private final EgresadoSigenuService egresadoSigenuService;

    // Se ejecuta el 1 de enero de cada año a las 2:00 AM
    @Scheduled(cron = "0 0 2 1 1 *")
    public void executeAnnualImport() {
        try {
            System.out.println("Iniciando importación anual de datos SIGENU...");

            // Importar facultades
            facultadSigenuService.importarFacultades();
            System.out.println("Importación de facultades completada.");

            // Importar tipos de curso
            tipoCursoSigenuService.importarTiposCurso();
            System.out.println("Importación de tipos de curso completada.");

            // Importar carreras
            carreraSigenuService.importarCarreras();
            System.out.println("Importación de carreras completada.");

            // Importar nuevos egresados del año actual
            egresadoSigenuService.importarNuevosEgresadosAnual();
            System.out.println("Importación de nuevos egresados anual completada.");

            System.out.println("Importación anual finalizada exitosamente.");
        } catch (Exception e) {
            System.err.println("Error durante la importación anual: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
