package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.DTO.SimpleDTO.CarreraSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.MunicipioSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.TipoCursoSimpleDTO;
import com.Egresados.backend_p.e.Utils.Enum.Sexo;
import lombok.Data;

@Data
public class EgresadoDTO {

    private String ci;
    private String nombre;
    private int telefono;
    private String correo;
    private Integer añoGraduacion;
    private Sexo sexo;
    private String direccion;
    private CarreraSimpleDTO carrera;
    private MunicipioSimpleDTO municipio;

}
