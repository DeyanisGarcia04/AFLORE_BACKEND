package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service;

import com.Egresados.backend_p.e.Entity.TipoCurso;
import com.Egresados.backend_p.e.Repository.TipoCursoRepository;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO.TipoCursoDTO;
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
public class TipoCursoSigenuService {

    private final RestTemplate restTemplate;
    private final TipoCursoRepository tipoCursoRepository;

    @Value("${sigenu.api.course.type.url}")
    private String courseTypeUrl;

    public void importarTiposCurso() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<TipoCursoDTO[]> response = restTemplate.exchange(
                    courseTypeUrl,
                    HttpMethod.GET,
                    entity,
                    TipoCursoDTO[].class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Arrays.stream(response.getBody())
                        .map(this::convertirATipoCurso)
                        .forEach(tipoCursoRepository::save);

                System.out.println("Importación de tipos de curso completada exitosamente");
            } else {
                System.out.println("Error en la respuesta: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("Error en la importación de tipos de curso: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private TipoCurso convertirATipoCurso(TipoCursoDTO dto) {
        TipoCurso tipoCurso = new TipoCurso();
        tipoCurso.setId(dto.getIdCurso());
        tipoCurso.setNombre(dto.getNombre());

        // Usar short_name como siglas, si no está disponible, generar siglas del nombre
        if (dto.getShort_name() != null && !dto.getShort_name().trim().isEmpty()) {
            tipoCurso.setSiglas(dto.getShort_name());
        } else {
            tipoCurso.setSiglas(SiglasUtils.generarSiglas(dto.getNombre()));
        }

        return tipoCurso;
    }

}
