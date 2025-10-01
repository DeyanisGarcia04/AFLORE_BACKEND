package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service;

import com.Egresados.backend_p.e.Entity.Facultad;
import com.Egresados.backend_p.e.Repository.FacultadRepository;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO.FacultadDTO;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.SiglasUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class FacultadSigenuService {

    private final RestTemplate restTemplate;
    private final FacultadRepository facultadRepository;

    @Value("${sigenu.faculties.url}")
    private String facultiesUrl;

    public void importarFacultades() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<FacultadDTO[]> response = restTemplate.exchange(
                    facultiesUrl,
                    HttpMethod.GET,
                    entity,
                    FacultadDTO[].class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Arrays.stream(response.getBody())
                        .filter(dto -> dto.getIdFacultad() != null && !dto.getIdFacultad().trim().isEmpty())
                        .map(this::convertirAFacultad)
                        .forEach(facultadRepository::save);

                System.out.println("Importación completada exitosamente");
            } else {
                System.out.println("Error en la respuesta: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("Error en la importación: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Facultad convertirAFacultad(FacultadDTO dto) {
        Facultad facultad = new Facultad();
        facultad.setId(dto.getIdFacultad());
        facultad.setNombre(dto.getNombre());
        facultad.setSiglas(SiglasUtils.generarSiglas(dto.getNombre()));
        return facultad;
    }

}
