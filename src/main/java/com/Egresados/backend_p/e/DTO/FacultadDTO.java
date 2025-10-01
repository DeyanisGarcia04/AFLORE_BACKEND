package com.Egresados.backend_p.e.DTO;

import lombok.Data;

@Data
public class FacultadDTO {

    private String id;
    private String siglas;
    private String nombre;

    public FacultadDTO(String id, String siglas, String nombre) {
        this.id = id;
        this.siglas = siglas;
        this.nombre = nombre;
    }

    public FacultadDTO() {}
}
