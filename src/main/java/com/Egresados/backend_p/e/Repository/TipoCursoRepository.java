package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.TipoCurso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoCursoRepository extends JpaRepository<TipoCurso, String> {

    Optional<TipoCurso> findByNombreIgnoreCase(String nombre);
    Optional<TipoCurso> findBySiglasIgnoreCase(String siglas);
    boolean existsBySiglas(String siglas);

}
