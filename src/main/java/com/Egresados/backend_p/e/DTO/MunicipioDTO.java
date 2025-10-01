package com.Egresados.backend_p.e.DTO;

import com.Egresados.backend_p.e.DTO.SimpleDTO.EgresadoSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.ProvinciaSimpleDTO;
import lombok.Data;

import java.util.List;

@Data
public class MunicipioDTO {

    private Long id;
    private String nombre;
    private ProvinciaSimpleDTO provincia;
    private List<EgresadoSimpleDTO> egresados;

}
