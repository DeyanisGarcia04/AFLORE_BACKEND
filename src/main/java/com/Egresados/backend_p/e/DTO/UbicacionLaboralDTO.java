package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.DTO.SimpleDTO.EgresadoSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.EmpleadorSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.EntidadSimpleDTO;
import lombok.Data;

import java.util.Set;

@Data
public class UbicacionLaboralDTO {

    private Long id;
    private EgresadoSimpleDTO egresado;
    private EntidadSimpleDTO entidad;
    private Set<EmpleadorSimpleDTO> empleadores;
    private Integer añoInicio;
    private Integer añoFin;

}
