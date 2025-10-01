package com.Egresados.backend_p.e.Utils.Trazas.Repository;

import com.Egresados.backend_p.e.Utils.Trazas.Entity.TrazaOperacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TrazaOperacionRepository extends JpaRepository<TrazaOperacion, Long> {

    @Modifying
    @Query("DELETE FROM TrazaOperacion t WHERE t.fechaHora < :fechaLimite")
    int deleteByFechaHoraBefore(@Param("fechaLimite") LocalDateTime fechaLimite);

    @Query("SELECT COUNT(t) FROM TrazaOperacion t WHERE t.fechaHora < :fecha")
    long countByFechaHoraBefore(@Param("fecha") LocalDateTime fecha);
}
