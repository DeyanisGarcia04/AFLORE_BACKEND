package com.Egresados.backend_p.e.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Municipio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provinciaId", nullable = false)
    @JsonIgnoreProperties({"municipios", "hibernateLazyInitializer", "handler"})
    private Provincia provincia;

    @OneToMany(mappedBy = "municipio", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    @JsonIgnore
    private List<Egresado> egresados = new ArrayList<>();

    public Municipio() {
    }

    public Municipio(String nombre, Provincia provincia) {
        this.nombre = normalizarNombre(nombre);
        this.provincia = provincia;
        this.egresados = new ArrayList<>();
    }

    private String normalizarNombre(String nombre) {
        if (nombre == null) return null;

        return nombre.toUpperCase()
                .replace("Á", "A")
                .replace("É", "E")
                .replace("Í", "I")
                .replace("Ó", "O")
                .replace("Ú", "U")
                .replace("Ü", "U");
    }
}
