package com.Egresados.backend_p.e.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "tipoCurso")
public class TipoCurso {

    @Id
    private String id;

    private String siglas;
    private String nombre;

}
