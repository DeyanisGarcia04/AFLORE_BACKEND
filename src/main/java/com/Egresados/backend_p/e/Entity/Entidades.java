package com.Egresados.backend_p.e.Entity;

import com.Egresados.backend_p.e.Utils.Enum.TipoEntidad;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Data;

import java.util.*;

@Data
@Entity
@Table(name = "entidades")
public class Entidades {

    @Id
    private String siglas;

    private String nombre;
    @Enumerated(EnumType.STRING)
    private TipoEntidad tipoEntidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orgSiglas")
    @JsonIgnoreProperties({"entidades", "hibernateLazyInitializer", "handler"})
    private Organismo organismo;

    @ManyToMany(mappedBy = "entidades")
    @JsonIgnore
    private Set<Empleadores> empleadores = new HashSet<>();

    @OneToMany(mappedBy = "entidad", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<UbicacionLaboral> ubicacionLaborals = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Entidades)) return false;
        Entidades entidad = (Entidades) o;
        return Objects.equals(siglas, entidad.siglas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(siglas);
    }
}