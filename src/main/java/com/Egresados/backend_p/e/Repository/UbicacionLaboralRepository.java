package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.UbicacionLaboral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UbicacionLaboralRepository extends JpaRepository<UbicacionLaboral, Long> {

    @Query("SELECT DISTINCT ul FROM UbicacionLaboral ul " +
            "LEFT JOIN FETCH ul.entidad " +
            "LEFT JOIN FETCH ul.empleadores " +
            "WHERE ul.egresado.ci = :ciEgresado")
    List<UbicacionLaboral> findByEgresadoCi(@Param("ciEgresado") String ci);

    @Query("SELECT DISTINCT ul FROM UbicacionLaboral ul JOIN FETCH ul.empleadores e WHERE e.ci = :ciEmpleador")
    List<UbicacionLaboral> findByEmpleadoresCi(@Param("ciEmpleador") String ciEmpleador);

    @Query("SELECT DISTINCT ul FROM UbicacionLaboral ul LEFT JOIN FETCH ul.egresado WHERE ul.id = :id")
    Optional<UbicacionLaboral> findByIdWithEgresado(@Param("id") Long id);
}