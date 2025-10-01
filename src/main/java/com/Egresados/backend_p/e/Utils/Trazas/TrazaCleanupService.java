package com.Egresados.backend_p.e.Utils.Trazas;

import com.Egresados.backend_p.e.Utils.Trazas.Repository.TrazaOperacionRepository;
import com.Egresados.backend_p.e.Utils.Trazas.Repository.TrazaSesionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class TrazaCleanupService {

    private final TrazaSesionRepository sesionRepository;
    private final TrazaOperacionRepository operacionRepository;

    public TrazaCleanupService(TrazaSesionRepository sesionRepository,
                               TrazaOperacionRepository operacionRepository) {
        this.sesionRepository = sesionRepository;
        this.operacionRepository = operacionRepository;
    }

    // Ejecutar todos los días a las 2:00 AM
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void cleanupOldTraces() {
        LocalDateTime fiveYearsAgo = LocalDateTime.now().minusYears(5);

        try {
            int sesionesEliminadas = sesionRepository.deleteByFechaHoraBefore(fiveYearsAgo);

            int operacionesEliminadas = operacionRepository.deleteByFechaHoraBefore(fiveYearsAgo);

            System.out.println("Limpieza completada: " + sesionesEliminadas +
                    " sesiones y " + operacionesEliminadas + " operaciones eliminadas");

        } catch (Exception e) {
            System.err.println("Error en limpieza de trazas: " + e.getMessage());
        }
    }
}
