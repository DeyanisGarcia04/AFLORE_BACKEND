package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.DTO.SimpleDTO.FacultadSimpleDTO;
import lombok.Data;

@Data
public class UsuarioDTO {

    private String usuario;
    private String rol;
    private FacultadSimpleDTO facultad;

}
