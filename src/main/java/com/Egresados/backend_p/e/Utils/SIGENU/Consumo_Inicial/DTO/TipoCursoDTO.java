package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TipoCursoDTO {

    @JsonProperty("IdCurso")
    private String IdCurso;

    private String nombre;
    private String short_name;

}
