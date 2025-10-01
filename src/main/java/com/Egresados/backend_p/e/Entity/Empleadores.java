package com.Egresados.backend_p.e.Entity;

import com.Egresados.backend_p.e.Utils.Enum.CategoriaOcupacional;
import com.Egresados.backend_p.e.Utils.Enum.ExperienciaLaboral;
import com.Egresados.backend_p.e.Utils.Enum.NivelEscolar;
import com.Egresados.backend_p.e.Utils.Enum.Sexo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.*;

@Data
@Entity
@Table(name = "empleadores")
public class Empleadores {

    @Id
    @Column(name = "ci", length = 11)
    private String ci;

    private String nombre;
    private int telefono;
    private String correo;
    @Enumerated(EnumType.STRING)
    private ExperienciaLaboral experienciaLaboral;
    @Enumerated(EnumType.STRING)
    private Sexo sexo;
    @Enumerated(EnumType.STRING)
    private NivelEscolar nivelEscolar;
    @Enumerated(EnumType.STRING)
    private CategoriaOcupacional categoriaOcupacional;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "empleadorEntidad",
            joinColumns = @JoinColumn(name = "empleadorCi"),
            inverseJoinColumns = @JoinColumn(name = "entidadSiglas")
    )
    @JsonIgnoreProperties({"ubicacionLaborals", "empleadores", "hibernateLazyInitializer", "handler"})
    private Set<Entidades> entidades = new HashSet<>();

    @ManyToMany(mappedBy = "empleadores")
    @JsonIgnore
    private Set<UbicacionLaboral> ubicacionLaborals = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Empleadores)) return false;
        Empleadores empleadores = (Empleadores) o;
        return Objects.equals(ci, empleadores.ci);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ci);
    }
}