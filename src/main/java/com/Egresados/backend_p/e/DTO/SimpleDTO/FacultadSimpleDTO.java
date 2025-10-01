package com.Egresados.backend_p.e.DTO.SimpleDTO;

import lombok.Data;

@Data
public class FacultadSimpleDTO {
    private String id;
    private String siglas;
    private String nombre;

    public FacultadSimpleDTO(String id, String siglas, String nombre) {
        this.id = id;
        this.siglas = siglas;
        this.nombre = nombre;
    }

    public FacultadSimpleDTO() {
    }
}
