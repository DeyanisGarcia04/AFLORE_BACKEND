package com.Egresados.backend_p.e.Utils;

import lombok.Data;

import java.util.Set;

@Data
public class UbicacionLaboralCreateDTO {
    private String egresadoCI;
    private String entidadSiglas;
    private Set<String> empleadoresCIs;
    private Integer añoInicio;
    private Integer añoFin;
}
