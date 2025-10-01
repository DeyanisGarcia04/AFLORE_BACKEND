package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Carrera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarreraRepository extends JpaRepository<Carrera, String> {

    List<Carrera> findByFacultadId(String facultadId);

    @Query("SELECT DISTINCT c FROM Carrera c LEFT JOIN FETCH c.facultad")
    List<Carrera> findAllWithFacultad();

    List<Carrera> findByNombreContainingIgnoreCase(String nombre);

    Optional<Carrera> findByNombreIgnoreCase(String nombre);
    Optional<Carrera> findBySiglasIgnoreCase(String siglas);
}
