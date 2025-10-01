package com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.Service;

import com.Egresados.backend_p.e.Entity.Carrera;
import com.Egresados.backend_p.e.Entity.Egresado;
import com.Egresados.backend_p.e.Entity.Municipio;
import com.Egresados.backend_p.e.Entity.TipoCurso;
import com.Egresados.backend_p.e.Repository.CarreraRepository;
import com.Egresados.backend_p.e.Repository.EgresadoRepository;
import com.Egresados.backend_p.e.Repository.MunicipioRepository;
import com.Egresados.backend_p.e.Repository.TipoCursoRepository;
import com.Egresados.backend_p.e.Utils.Enum.Sexo;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO.StudentAllDataDto;
import com.Egresados.backend_p.e.Utils.SIGENU.Consumo_Inicial.DTO.StudentSearchDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Year;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class EgresadoSigenuService {

    private final RestTemplate restTemplate;
    private final EgresadoRepository egresadoRepository;
    private final CarreraRepository carreraRepository;
    private final MunicipioRepository municipioRepository;

    @Value("${sigenu.api.search.url}")
    private String searchUrl;

    @Value("${sigenu.api.student.data.url}")
    private String studentDataUrl;

    public void importarEgresados() {
        importarEgresados(null);
    }

    public void importarNuevosEgresadosAnual() {
        int añoActual = Year.now().getValue();
        importarEgresados(añoActual);
    }

    private void importarEgresados(Integer añoGraduacion) {
        try {
            // 1. Realizar la búsqueda de estudiantes
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String requestBody = "{\"academicSituation\": \"Egresado\", \"studentStatus\": \"Egresado\"}";
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<StudentSearchDto[]> searchResponse = restTemplate.exchange(
                    searchUrl,
                    HttpMethod.POST,
                    requestEntity,
                    StudentSearchDto[].class
            );

            if (searchResponse.getStatusCode().is2xxSuccessful() && searchResponse.getBody() != null) {
                // Filtrar manualmente los resultados para obtener solo los egresados
                List<StudentSearchDto> todosLosEstudiantes = Arrays.asList(searchResponse.getBody());
                List<StudentSearchDto> egresadosSearch = todosLosEstudiantes.stream()
                        .filter(estudiante -> "Egresado".equals(estudiante.getAcademicSituation()) &&
                                "Egresado".equals(estudiante.getStudentStatus()))
                        .collect(Collectors.toList());

                System.out.println("Estudiantes encontrados: " + todosLosEstudiantes.size());
                System.out.println("Egresados filtrados: " + egresadosSearch.size());

                // 2. Para cada egresado, obtener datos completos
                for (StudentSearchDto egresadoSearch : egresadosSearch) {
                    try {
                        String ci = egresadoSearch.getIdentification();

                        // Verificar si el egresado ya existe en la base de datos
                        if (añoGraduacion != null) {
                            Optional<Egresado> existente = egresadoRepository.findById(ci);
                            if (existente.isPresent()) {
                                System.out.println("Egresado con CI " + ci + " ya existe, se omite.");
                                continue;
                            }
                        }

                        ResponseEntity<StudentAllDataDto[]> dataResponse = restTemplate.exchange(
                                studentDataUrl + ci,
                                HttpMethod.GET,
                                null,
                                StudentAllDataDto[].class
                        );

                        if (dataResponse.getStatusCode().is2xxSuccessful() &&
                                dataResponse.getBody() != null &&
                                dataResponse.getBody().length > 0) {

                            StudentAllDataDto studentData = dataResponse.getBody()[0];
                            Egresado egresado = convertirAEgresado(studentData, egresadoSearch);

                            if (egresado != null) {
                                // Establecer año de graduación si se proporciona
                                if (añoGraduacion != null) {
                                    egresado.setAñoGraduacion(añoGraduacion);
                                }

                                egresadoRepository.save(egresado);
                                System.out.println("Egresado importado: " + egresado.getNombre());
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error obteniendo datos para CI: " + egresadoSearch.getIdentification() + " - " + e.getMessage());
                        e.printStackTrace();
                    }
                }
                System.out.println("Importación de egresados completada");
            }
        } catch (Exception e) {
            System.err.println("Error en la importación de egresados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Egresado convertirAEgresado(StudentAllDataDto dto, StudentSearchDto searchDto) {
        if (dto.getPersonalData() == null) {
            System.err.println("Datos personales nulos para CI: " + searchDto.getIdentification());
            return null;
        }

        Egresado egresado = new Egresado();
        egresado.setCi(dto.getPersonalData().getIdentification());

        // Construir nombre completo
        String nombreCompleto = Stream.of(
                        dto.getPersonalData().getName(),
                        dto.getPersonalData().getMiddleName(),
                        dto.getPersonalData().getLastName()
                )
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" "));
        egresado.setNombre(nombreCompleto);

        // Convertir teléfono - extraer solo los últimos 8 dígitos
        if (dto.getPersonalData().getPhone() != null) {
            try {
                String phone = dto.getPersonalData().getPhone();
                // Extraer solo la parte después del paréntesis de cierre
                int closingParenIndex = phone.indexOf(')');
                if (closingParenIndex != -1 && closingParenIndex + 1 < phone.length()) {
                    phone = phone.substring(closingParenIndex + 1).trim();
                }

                // Eliminar todos los caracteres no numéricos
                String numericPhone = phone.replaceAll("[^0-9]", "");

                // Tomar los últimos 8 dígitos y convertir a int
                if (numericPhone.length() >= 8) {
                    String lastEightDigits = numericPhone.substring(numericPhone.length() - 8);
                    egresado.setTelefono(Integer.parseInt(lastEightDigits));
                } else if (!numericPhone.isEmpty()) {
                    // Si tiene menos de 8 dígitos, convertir directamente
                    egresado.setTelefono(Integer.parseInt(numericPhone));
                } else {
                    // Si está vacío, establecer 0
                    egresado.setTelefono(0);
                }
            } catch (NumberFormatException e) {
                System.err.println("Formato de teléfono inválido: " + dto.getPersonalData().getPhone());
                egresado.setTelefono(0);
            }
        } else {
            egresado.setTelefono(0);
        }

        egresado.setCorreo(dto.getPersonalData().getEmail());
        egresado.setAñoGraduacion(null);

        // Convertir sexo
        if (dto.getPersonalData().getSex() != null) {
            if (dto.getPersonalData().getSex().equalsIgnoreCase("Femenino")) {
                egresado.setSexo(Sexo.FEMENINO);
            } else if (dto.getPersonalData().getSex().equalsIgnoreCase("Masculino")) {
                egresado.setSexo(Sexo.MASCULINO);
            }
        }

        egresado.setDireccion(dto.getPersonalData().getAddress());

        // Buscar y asignar carrera
        if (searchDto.getIdCareer() != null) {
            Optional<Carrera> carreraOpt = carreraRepository.findById(searchDto.getIdCareer());
            carreraOpt.ifPresent(egresado::setCarrera);
        }

        // Buscar y asignar municipio por nombre
        if (dto.getPersonalData().getTown() != null) {
            Optional<Municipio> municipioOpt = municipioRepository.findByNombre(dto.getPersonalData().getTown());
            if (municipioOpt.isPresent()) {
                egresado.setMunicipio(municipioOpt.get());
            } else {
                System.err.println("Municipio no encontrado: " + dto.getPersonalData().getTown() + " para CI: " + dto.getPersonalData().getIdentification());
            }
        }

        return egresado;
    }
}
