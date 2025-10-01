package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Egresado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EgresadoRepository extends JpaRepository<Egresado, String> {

    @Query("SELECT e FROM Egresado e " +
            "LEFT JOIN FETCH e.carrera c " +
            "LEFT JOIN FETCH e.municipio m " +
            "WHERE e.ci = :ci")
    Optional<Egresado> findByCiWithRelations(@Param("ci") String ci);

    @Query("SELECT e FROM Egresado e " +
            "LEFT JOIN FETCH e.carrera c " +
            "LEFT JOIN FETCH c.facultad " +
            "LEFT JOIN FETCH e.municipio")
    List<Egresado> findAllWithRelations();

    List<Egresado> findByAñoGraduacionAndCarreraSiglas(int añoGraduacion, String carreraSiglas);

    @Query("SELECT e FROM Egresado e WHERE e.ci LIKE %:ciFragment%")
    List<Egresado> findByCiContaining(@Param("ciFragment") String ciFragment);
}