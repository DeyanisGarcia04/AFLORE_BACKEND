package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Facultad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FacultadRepository extends JpaRepository<Facultad, String> {

    Page<Facultad> findAll(Pageable pageable);
    List<Facultad> findAllByOrderByNombre();

    @Query("SELECT f FROM Facultad f WHERE LOWER(f.nombre) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(f.siglas) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Facultad> searchFacultades(@Param("query") String query, Pageable pageable);

}
