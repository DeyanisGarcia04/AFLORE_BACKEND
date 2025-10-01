package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.DTO.SimpleDTO.OrganismoSimpleDTO;
import com.Egresados.backend_p.e.Utils.Enum.TipoEntidad;
import lombok.Data;

@Data
public class EntidadDTO {

    private String siglas;
    private String nombre;
    private TipoEntidad tipoEntidad;
    private OrganismoSimpleDTO organismo;

}
