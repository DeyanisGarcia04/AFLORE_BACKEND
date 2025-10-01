package com.Egresados.backend_p.e.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "carrera")
public class Carrera {

    @Id
    private String id;

    private String siglas;
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "facId")
    @JsonIgnoreProperties({"carreras", "usuarios", "hibernateLazyInitializer", "handler"})
    private Facultad facultad;

    @ManyToOne
    @JoinColumn(name = "tipo_curso_id")
    @JsonIgnoreProperties({"carreras", "hibernateLazyInitializer", "handler"})
    private TipoCurso tipoCurso;

    @OneToMany(mappedBy = "carrera", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"carrera", "hibernateLazyInitializer", "handler"})
    private List<Egresado> egresados = new ArrayList<>();
}
