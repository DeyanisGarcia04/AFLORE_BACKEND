package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.DTO.SimpleDTO.FacultadSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.TipoCursoSimpleDTO;
import lombok.Data;

@Data
public class CarreraDTO {

    private String id;
    private String siglas;
    private String nombre;
    private FacultadSimpleDTO facultad;
    private TipoCursoSimpleDTO tipoCurso;

}
