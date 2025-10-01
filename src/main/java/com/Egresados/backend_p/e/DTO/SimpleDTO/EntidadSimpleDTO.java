package com.Egresados.backend_p.e.DTO.SimpleDTO;

import com.Egresados.backend_p.e.Utils.Enum.TipoEntidad;
import lombok.Data;

@Data
public class EntidadSimpleDTO {
    private String siglas;
    private String nombre;
    private TipoEntidad tipoEntidad;
    private OrganismoSimpleDTO organismo;
}
