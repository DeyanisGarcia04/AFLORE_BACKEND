package com.Egresados.backend_p.e.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "organismo")
public class Organismo {

    @Id
    private String siglas;

    private String nombre;

    @OneToMany(mappedBy = "organismo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"organismo", "hibernateLazyInitializer", "handler"})
    private List<Entidades> entidades = new ArrayList<>();
}
