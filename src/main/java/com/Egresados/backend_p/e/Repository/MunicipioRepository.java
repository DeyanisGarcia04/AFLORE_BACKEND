package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Municipio;
import com.Egresados.backend_p.e.Entity.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MunicipioRepository extends JpaRepository<Municipio, Long> {

    @Query("SELECT m FROM Municipio m WHERE m.provincia.id = :provinciaId")
    List<Municipio> findByProvinciaId(@Param("provinciaId") Long provinciaId);

    Optional<Municipio> findByNombre(String nombre);

    boolean existsByNombreAndProvincia(String nombre, Provincia provincia);
}
