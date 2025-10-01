package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Entidades;
import com.Egresados.backend_p.e.Entity.Organismo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntidadRepository extends JpaRepository<Entidades, String> {

    @Query("SELECT e FROM Entidades e WHERE e.organismo.siglas = :orgSiglas AND UPPER(e.tipoEntidad) = UPPER(:tipoEntidad)")
    List<Entidades> findByOrganismoSiglasAndTipoEntidad(
            @Param("orgSiglas") String orgSiglas,
            @Param("tipoEntidad") String tipoEntidad
    );

    @Query("SELECT DISTINCT e FROM Entidades e LEFT JOIN FETCH e.organismo")
    List<Entidades> findAllWithOrganismo();

    @Query("SELECT e.siglas, e.nombre, COUNT(ul.egresado.ci) " +
            "FROM Entidades e " +
            "LEFT JOIN e.ubicacionLaborals ul " +
            "GROUP BY e.siglas, e.nombre " +
            "ORDER BY COUNT(ul.egresado.ci) DESC")
    List<Object[]> countEgresadosByEntidad();

    @Query("SELECT e.siglas, e.nombre, COUNT(ul.egresado.ci) " +
            "FROM Entidades e " +
            "LEFT JOIN e.ubicacionLaborals ul " +
            "GROUP BY e.siglas, e.nombre " +
            "ORDER BY COUNT(ul.egresado.ci) DESC")
    Page<Object[]> findTop10EntidadesByEgresados(Pageable pageable);

}
