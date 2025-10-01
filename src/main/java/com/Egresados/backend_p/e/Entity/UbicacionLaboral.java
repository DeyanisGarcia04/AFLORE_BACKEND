package com.Egresados.backend_p.e.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@Table(name = "ubicacionLaboral")
public class UbicacionLaboral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "egresadoCI", nullable = false)
    @JsonBackReference(value = "egresado-UL")
    private Egresado egresado;

    @ManyToOne
    @JoinColumn(name = "entidadSiglas", nullable = false)
    @JsonIgnoreProperties({"organismo", "empleadores", "ubicacionLaborals"})
    private Entidades entidad;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "ubicacionLaboralEmpleador",
            joinColumns = @JoinColumn(name = "ubicacionLaboralId"),
            inverseJoinColumns = @JoinColumn(name = "empleadorCi")
    )
    @JsonIgnoreProperties("ubicacionLaborals")
    private Set<Empleadores> empleadores = new HashSet<>();

    private Integer añoInicio;
    private Integer añoFin;
}