package com.Egresados.backend_p.e.Entity;

import com.Egresados.backend_p.e.Utils.Enum.Sexo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "egresado")
public class Egresado {

    @Id
    @Column(name = "ci", length = 11)
    private String ci;

    private String nombre;
    private int telefono;
    private String correo;
    private Integer añoGraduacion;
    @Enumerated(EnumType.STRING)
    private Sexo sexo;
    private String direccion;

    @ManyToOne
    @JoinColumn(name = "carreraId")
    @JsonIgnoreProperties({"egresados", "facultad", "hibernateLazyInitializer", "handler"})
    private Carrera carrera;

    @ManyToOne
    @JoinColumn(name = "municipioId")
    @JsonIgnoreProperties({"egresados", "hibernateLazyInitializer", "handler"})
    private Municipio municipio;

    @OneToMany(mappedBy = "egresado", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<UbicacionLaboral> ubicacionLaborals = new ArrayList<>();
}
