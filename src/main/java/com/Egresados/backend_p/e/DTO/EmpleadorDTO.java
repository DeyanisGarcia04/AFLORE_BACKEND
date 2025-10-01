package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.DTO.SimpleDTO.EntidadSimpleDTO;
import com.Egresados.backend_p.e.Utils.Enum.CategoriaOcupacional;
import com.Egresados.backend_p.e.Utils.Enum.ExperienciaLaboral;
import com.Egresados.backend_p.e.Utils.Enum.NivelEscolar;
import com.Egresados.backend_p.e.Utils.Enum.Sexo;
import lombok.Data;

import java.util.Set;

@Data
public class EmpleadorDTO {

    private String ci;
    private String nombre;
    private int telefono;
    private String correo;
    private ExperienciaLaboral experienciaLaboral;
    private Sexo sexo;
    private NivelEscolar nivelEscolar;
    private CategoriaOcupacional categoriaOcupacional;
    private Set<EntidadSimpleDTO> entidades;

}
