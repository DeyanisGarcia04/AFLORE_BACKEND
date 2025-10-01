package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProvinciaRepository extends JpaRepository<Provincia, Long> {

    boolean existsByNombre(String nombre);
    Optional<Provincia> findByNombre(String nombre);

}
