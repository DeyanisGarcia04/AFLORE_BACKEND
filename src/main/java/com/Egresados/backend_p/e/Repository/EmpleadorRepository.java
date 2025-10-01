package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Empleadores;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmpleadorRepository extends JpaRepository<Empleadores, String> {

    @Query("SELECT DISTINCT e FROM Empleadores e LEFT JOIN FETCH e.entidades")
    List<Empleadores> findAllWithEntidades();

    @Query("SELECT DISTINCT e FROM Empleadores e JOIN FETCH e.entidades ent WHERE ent.siglas = :siglas")
    List<Empleadores> findByEntidadesSiglas(@Param("siglas") String siglas);
}
