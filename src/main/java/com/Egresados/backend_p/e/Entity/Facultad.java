package com.Egresados.backend_p.e.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "facultad")
public class Facultad {

    @Id
    @Column(nullable = false)
    private String id;

    private String siglas;
    private String nombre;

    @OneToMany(mappedBy = "facultad", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("facultad")
    private List<Carrera> carreras = new ArrayList<>();
    @OneToMany(mappedBy = "facultad", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("facultad")
    private List<Usuario> usuarios = new ArrayList<>();

}
