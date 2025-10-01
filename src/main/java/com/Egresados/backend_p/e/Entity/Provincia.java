package com.Egresados.backend_p.e.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Provincia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @OneToMany(mappedBy = "provincia", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"provincia", "hibernateLazyInitializer", "handler"})
    private List<Municipio> municipios = new ArrayList<>();

    public Provincia(String nombre) {
        this.nombre = normalizarNombre(nombre);
    }

    public Provincia() {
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
