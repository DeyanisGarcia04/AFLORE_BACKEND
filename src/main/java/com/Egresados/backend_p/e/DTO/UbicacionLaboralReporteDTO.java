package com.Egresados.backend_p.e.DTO;

import lombok.Data;

import java.util.List;

@Data
public class UbicacionLaboralReporteDTO {

    private Long id;
    private String entidad;
    private Integer añoInicio;
    private Integer añoFin;
    private List<String> empleadores;
    private String egresadoNombre;
    private String egresadoCi;
    private String carrera;

}
