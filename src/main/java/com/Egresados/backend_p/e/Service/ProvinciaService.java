package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.SimpleDTO.ProvinciaSimpleDTO;
import com.Egresados.backend_p.e.Entity.Provincia;
import com.Egresados.backend_p.e.Repository.ProvinciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProvinciaService {

    @Autowired
    ProvinciaRepository provinciaRepository;

    public List<ProvinciaSimpleDTO> findAll() {
        return provinciaRepository.findAll()
                .stream()
                .map(this::toSimpleDTO)
                .collect(Collectors.toList());
    }

    public static List<Provincia> obtenerProvinciasCuba() {
        return Arrays.asList(
                new Provincia("Pinar del Río"),
                new Provincia("Artemisa"),
                new Provincia("La Habana"),
                new Provincia("Mayabeque"),
                new Provincia("Matanzas"),
                new Provincia("Cienfuegos"),
                new Provincia("Villa Clara"),
                new Provincia("Sancti Spíritus"),
                new Provincia("Ciego de Ávila"),
                new Provincia("Camagüey"),
                new Provincia("Las Tunas"),
                new Provincia("Holguín"),
                new Provincia("Granma"),
                new Provincia("Santiago de Cuba"),
                new Provincia("Guantánamo"),
                new Provincia("Isla de la Juventud")
        );
    }

    public void guardarProvincias() {
        List<Provincia> provincias = obtenerProvinciasCuba();

        for (Provincia provincia : provincias) {
            if (!provinciaRepository.existsByNombre(provincia.getNombre())) {
                provinciaRepository.save(provincia);
            }
        }
    }

    public ProvinciaSimpleDTO toSimpleDTO(Provincia provincia) {
        ProvinciaSimpleDTO dto = new ProvinciaSimpleDTO();
        dto.setId(provincia.getId());
        dto.setNombre(provincia.getNombre());
        return dto;
    }

    public Provincia fromSimpleDTO(ProvinciaSimpleDTO dto) {
        Provincia provincia = new Provincia();
        provincia.setId(dto.getId());
        provincia.setNombre(dto.getNombre());
        return provincia;
    }
}