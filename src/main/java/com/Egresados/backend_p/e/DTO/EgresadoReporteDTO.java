package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.Utils.Enum.Sexo;
import lombok.Data;

@Data
public class EgresadoReporteDTO {

    private String ci;
    private String nombre;
    private int telefono;
    private Sexo sexo;
    private String tipoCurso;
    private String municipio;

}
