package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service;

import com.Egresados.backend_p.e.Entity.Carrera;
import com.Egresados.backend_p.e.Entity.Facultad;
import com.Egresados.backend_p.e.Entity.TipoCurso;
import com.Egresados.backend_p.e.Repository.CarreraRepository;
import com.Egresados.backend_p.e.Repository.FacultadRepository;
import com.Egresados.backend_p.e.Repository.TipoCursoRepository;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO.CarreraDTO;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO.FacultadDTO;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.SiglasUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Array;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarreraSigenuService {

    private final RestTemplate restTemplate;
    private final CarreraRepository carreraRepository;
    private final FacultadRepository facultadRepository;
    private final TipoCursoRepository tipoCursoRepository;

    @Value("${sigenu.api.career.url}")
    private String careersUrl;

    public void importarCarreras() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<CarreraDTO[]> response = restTemplate.exchange(
                    careersUrl,
                    HttpMethod.GET,
                    entity,
                    CarreraDTO[].class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                List<CarreraDTO> carrerasConFacultad = Arrays.stream(response.getBody())
                        .filter(carrera -> carrera.getFacultad() != null && !carrera.getFacultad().trim().isEmpty())
                        .collect(Collectors.toList());

                System.out.println("Total carreras encontradas: " + response.getBody().length);
                System.out.println("Carreras con facultad asignada: " + carrerasConFacultad.size());

                carrerasConFacultad.stream()
                        .map(this::convertirACarrera)
                        .filter(carrera -> carrera.getFacultad() != null) // Filtrar las que tienen facultad válida
                        .forEach(carreraRepository::save);

                System.out.println("Importación de carreras completada exitosamente");
            } else {
                System.out.println("Error en la respuesta: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("Error en la importación de carreras: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Carrera convertirACarrera(CarreraDTO dto) {
        Carrera carrera = new Carrera();

        // Verificar que el ID no sea nulo
        if (dto.getIdCarrera() == null || dto.getIdCarrera().trim().isEmpty()) {
            System.err.println("ID de carrera nulo o vacío para: " + dto.getNombre());
            return null;
        }

        carrera.setId(dto.getIdCarrera());
        carrera.setNombre(dto.getNombre());
        carrera.setSiglas(SiglasUtils.generarSiglas(dto.getNombre()));

        // Buscar la facultad por ID
        if (dto.getFacultad() != null && !dto.getFacultad().trim().isEmpty()) {
            Optional<Facultad> facultadOpt = facultadRepository.findById(dto.getFacultad());

            if (facultadOpt.isPresent()) {
                carrera.setFacultad(facultadOpt.get());
            } else {
                System.err.println("No se encontró facultad con ID: " + dto.getFacultad() + " para la carrera: " + dto.getNombre());
            }
        }

        // Buscar el tipo de curso por ID
        if (dto.getTipo_curso() != null && !dto.getTipo_curso().trim().isEmpty()) {
            Optional<TipoCurso> tipoCursoOpt = tipoCursoRepository.findById(dto.getTipo_curso());

            if (tipoCursoOpt.isPresent()) {
                carrera.setTipoCurso(tipoCursoOpt.get());
            } else {
                System.err.println("No se encontró tipo de curso con ID: " + dto.getTipo_curso() + " para la carrera: " + dto.getNombre());
            }
        }

        return carrera;
    }

}
