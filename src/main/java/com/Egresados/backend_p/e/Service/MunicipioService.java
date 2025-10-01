package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.MunicipioDTO;
import com.Egresados.backend_p.e.DTO.ProvinciaDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.ProvinciaSimpleDTO;
import com.Egresados.backend_p.e.Entity.Municipio;
import com.Egresados.backend_p.e.Entity.Provincia;
import com.Egresados.backend_p.e.Repository.MunicipioRepository;
import com.Egresados.backend_p.e.Repository.ProvinciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MunicipioService {

    @Autowired
    private MunicipioRepository municipioRepository;
    @Autowired
    private ProvinciaRepository provinciaRepository;

    public List<MunicipioDTO> getMunicipiosFiltrados(Long provinciaId) {
        List<Municipio> municipios = municipioRepository.findByProvinciaId(provinciaId);
        return municipios.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private MunicipioDTO toDTO(Municipio municipio) {
        MunicipioDTO dto = new MunicipioDTO();
        dto.setId(municipio.getId());
        dto.setNombre(municipio.getNombre());

        if (municipio.getProvincia() != null) {
            ProvinciaSimpleDTO provinciaDTO = new ProvinciaSimpleDTO();
            provinciaDTO.setId(municipio.getProvincia().getId());
            provinciaDTO.setNombre(municipio.getProvincia().getNombre());
            dto.setProvincia(provinciaDTO);
        }

        return dto;
    }

    public static Map<String, List<String>> obtenerMunicipiosPorProvincia() {
        Map<String, List<String>> municipiosPorProvincia = new HashMap<>();

        // Pinar del Río
        municipiosPorProvincia.put("PINAR DEL RIO", Arrays.asList(
                "CONSOLACION DEL SUR", "GUANE", "LA PALMA", "LOS PALACIOS", "MANTUA",
                "MINAS DE MATAHAMBRE", "PINAR DEL RIO", "SAN JUAN Y MARTINEZ", "SAN LUIS",
                "SANDINO", "VIÑALES"
        ));

        // Artemisa
        municipiosPorProvincia.put("ARTEMISA", Arrays.asList(
                "ALQUIZAR", "ARTEMISA", "BAUTA", "CAIMITO", "GUIRA DE MELENA",
                "GUANAJAY", "MARIEL", "SAN ANTONIO DE LOS BAÑOS", "BAHIA HONDA",
                "CANDELARIA", "SAN CRISTOBAL"
        ));

        // La Habana
        municipiosPorProvincia.put("LA HABANA", Arrays.asList(
                "ARROYO NARANJO", "BOYEROS", "CENTRO HABANA", "CERRO", "COTORRO",
                "DIEZ DE OCTUBRE", "GUANABACOA", "LA HABANA DEL ESTE", "LA HABANA VIEJA",
                "LA LISA", "MARIANAO", "PLAYA", "PLAZA DE LA REVOLUCION", "REGLA", "SAN MIGUEL DEL PADRON"
        ));

        // Mayabeque
        municipiosPorProvincia.put("MAYABEQUE", Arrays.asList(
                "BEJUCAL", "SAN JOSE DE LAS LAJAS", "JARUCO", "SANTA CRUZ DEL NORTE",
                "GUINES", "MELENA DEL SUR", "BATABANO", "QUIVICAN", "NUEVA PAZ", "MADRUGA"
        ));

        // Matanzas
        municipiosPorProvincia.put("MATANZAS", Arrays.asList(
                "CALIMETE", "CIENAGA DE ZAPATA", "COLON", "JAGUEY GRANDE", "JOVELLANOS",
                "LIMONAR", "LOS ARABOS", "MARTI", "MATANZAS", "PEDRO BETANCOURT", "PERICO",
                "UNION DE REYES", "CARLOS ROJAS", "CARDENAS"
        ));

        // Cienfuegos
        municipiosPorProvincia.put("CIENFUEGOS", Arrays.asList(
                "AGUADA DE PASAJEROS", "CIENFUEGOS", "CRUCES", "CUMANAYAGUA", "PALMIRA",
                "RODAS", "SANTA ISABEL DE LAS LAJAS", "ABREUS", "LAJAS"
        ));

        // Villa Clara
        municipiosPorProvincia.put("VILLA CLARA", Arrays.asList(
                "CAIBARIEN", "CAMAJUANI", "CIFUENTES", "CORRALILLO", "ENCINOSA",
                "MANICARAGUA", "PLACETAS", "QUEMADO DE GUINES", "REMEDIOS", "SAGUA LA GRANDE",
                "SANTA CLARA", "SANTO DOMINGO", "RANCHUELO", "SANTA ISABEL", "SAN JUAN DE LOS YERAS"
        ));

        // Sancti Spíritus
        municipiosPorProvincia.put("SANCTI SPIRITUS", Arrays.asList(
                "CABAIGUAN", "FOMENTO", "JATIBONICO", "LA SIERPE", "SANCTI SPIRITUS",
                "TAGUASCO", "TRINIDAD", "YAGUAJAY"
        ));

        // Ciego de Ávila
        municipiosPorProvincia.put("CIEGO DE AVILA", Arrays.asList(
                "BARAGUA", "BOLIVIA", "CHAMBAS", "CIEGO DE AVILA", "COPERO",
                "FLORENCIA", "MAJAGUA", "MORON", "PRIMERO DE ENERO", "VENEZUELA"
        ));

        // Camagüey
        municipiosPorProvincia.put("CAMAGUEY", Arrays.asList(
                "CAMAGUEY", "CARLOS MANUEL DE CESPEDES", "ESMERALDA", "FLORIDA", "GUAIMARO",
                "JIMAGUAYU", "MINAS", "NAJASA", "NUEVITAS", "SANTA CRUZ DEL SUR", "SIBAYU",
                "SIERRA DE CUBITAS", "VERTIENTES"
        ));

        // Las Tunas
        municipiosPorProvincia.put("LAS TUNAS", Arrays.asList(
                "AMANCIO", "COLOMBIA", "JESUS MENENDEZ", "JOBABO", "LAS TUNAS",
                "MAJIBACOA", "MANATI", "PUERTO PADRE"
        ));

        // Holguín
        municipiosPorProvincia.put("HOLGUIN", Arrays.asList(
                "ANTILLA", "BAGUANOS", "BANES", "CACOCUM", "CALIXTO GARCIA",
                "CUETO", "FRANK PAIS", "GIBARA", "HOLGUIN", "MAYARI", "MOA",
                "RAFAEL FREYRE", "SAGUA DE TANAMO", "URBANO NORIS"
        ));

        // Granma
        municipiosPorProvincia.put("GRANMA", Arrays.asList(
                "BARTOLOME MASO", "BAYAMO", "BUEY ARRIBA", "CAMPECHUELA", "CIRO REDONDO",
                "GUISA", "JIGUANI", "MANZANILLO", "MEDIA LUNA", "NIQUERO", "PILON",
                "RIO CAUTO", "YARA"
        ));

        // Santiago de Cuba
        municipiosPorProvincia.put("SANTIAGO DE CUBA", Arrays.asList(
                "CONTRAMAESTRE", "GUAMA", "MAISO", "PALMA SORIANO", "SAN LUIS",
                "SANTIAGO DE CUBA", "SEGUNDO FRENTE", "SONGO LA MAYA", "TERCER FRENTE"
        ));

        // Guantánamo
        municipiosPorProvincia.put("GUANTANAMO", Arrays.asList(
                "BARACOA", "CAIMANERA", "EL SALVADOR", "GUANTANAMO", "IMIAS",
                "MAISI", "MANUEL TAMES", "NICETO PEREZ", "SAN ANTONIO DEL SUR", "YATERAS"
        ));

        // Isla de la Juventud
        municipiosPorProvincia.put("ISLA DE LA JUVENTUD", Arrays.asList(
                "ISLA DE LA JUVENTUD"
        ));

        return municipiosPorProvincia;
    }

    public void guardarMunicipios() {
        Map<String, List<String>> municipiosPorProvincia = obtenerMunicipiosPorProvincia();

        for (Map.Entry<String, List<String>> entry : municipiosPorProvincia.entrySet()) {
            String nombreProvincia = entry.getKey();
            List<String> municipios = entry.getValue();

            Optional<Provincia> provinciaOpt = provinciaRepository.findByNombre(nombreProvincia);

            if (provinciaOpt.isPresent()) {
                Provincia provincia = provinciaOpt.get();

                for (String nombreMunicipio : municipios) {
                    if (!municipioRepository.existsByNombreAndProvincia(nombreMunicipio, provincia)) {
                        Municipio municipio = new Municipio(nombreMunicipio, provincia);
                        municipioRepository.save(municipio);
                    }
                }
            }
        }
    }
}
