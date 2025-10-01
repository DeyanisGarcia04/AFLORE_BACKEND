package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CarreraDTO {

    @JsonProperty("idCarrera")
    private String idCarrera;

    private String nombre;
    private String tipo_curso;
    private String facultad;

}
