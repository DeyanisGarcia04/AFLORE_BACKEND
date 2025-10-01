package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.EgresadoReporteDTO;
import com.Egresados.backend_p.e.DTO.EntidadReporteDTO;
import com.Egresados.backend_p.e.DTO.UbicacionLaboralReporteDTO;
import com.Egresados.backend_p.e.Entity.Egresado;
import com.Egresados.backend_p.e.Entity.UbicacionLaboral;
import com.Egresados.backend_p.e.Repository.EgresadoRepository;
import com.Egresados.backend_p.e.Repository.EntidadRepository;
import com.Egresados.backend_p.e.Repository.UbicacionLaboralRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReporteService {

    @Autowired
    private EntidadRepository entidadRepository;
    @Autowired
    private EgresadoRepository egresadoRepository;
    @Autowired
    private UbicacionLaboralRepository ubicacionLaboralRepository;

    public List<EntidadReporteDTO> getTop10EntidadesByEgresados() {
        Pageable topTen = PageRequest.of(0, 10);
        return entidadRepository.findTop10EntidadesByEgresados(topTen).stream()
                .map(result -> {
                    EntidadReporteDTO dto = new EntidadReporteDTO();
                    dto.setSiglas((String) result[0]);
                    dto.setNombre((String) result[1]);
                    dto.setCantidadEgresados((Long) result[2]);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<EntidadReporteDTO> getAllEntidadesWithEgresadosCount() {
        return entidadRepository.countEgresadosByEntidad().stream()
                .map(result -> {
                    EntidadReporteDTO dto = new EntidadReporteDTO();
                    dto.setSiglas((String) result[0]);
                    dto.setNombre((String) result[1]);
                    dto.setCantidadEgresados((Long) result[2]);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<EgresadoReporteDTO> getEgresadosPorYearYCarrera(int añoGraduacion, String carreraSiglas) {
        List<Egresado> egresados = egresadoRepository.findByAñoGraduacionAndCarreraSiglas(añoGraduacion, carreraSiglas);

        return egresados.stream().map(e -> {
            EgresadoReporteDTO dto = new EgresadoReporteDTO();
            dto.setCi(e.getCi());
            dto.setNombre(e.getNombre());
            dto.setTelefono(e.getTelefono());
            dto.setSexo(e.getSexo());
            dto.setMunicipio(e.getMunicipio() != null ? e.getMunicipio().getNombre() : "N/A");
            return dto;
        }).collect(Collectors.toList());
    }

    public List<UbicacionLaboralReporteDTO> getUbicacionesLaboralesByEgresado(String ci) {
        List<UbicacionLaboral> ubicaciones = ubicacionLaboralRepository.findByEgresadoCi(ci);

        return ubicaciones.stream().map(ul -> {
            UbicacionLaboralReporteDTO dto = new UbicacionLaboralReporteDTO();
            dto.setId(ul.getId());
            dto.setEntidad(ul.getEntidad().getNombre());
            dto.setAñoInicio(ul.getAñoInicio());
            dto.setAñoFin(ul.getAñoFin());
            dto.setEgresadoNombre(ul.getEgresado().getNombre());
            dto.setEgresadoCi(ul.getEgresado().getCi());
            dto.setCarrera(ul.getEgresado().getCarrera().getNombre());

            List<String> empleadores = ul.getEmpleadores().stream()
                    .map(emp -> emp.getTelefono() > 0 ? emp.getNombre() + " - " + formatTelefono(emp.getTelefono()) : emp.getNombre())
                    .collect(Collectors.toList());
            dto.setEmpleadores(empleadores);

            return dto;
        }).collect(Collectors.toList());
    }

    private String formatTelefono(int telefono) {
        String telStr = String.valueOf(telefono);
        if (telStr.length() == 8) {
            return telStr.substring(0, 4) + "-" + telStr.substring(4);
        } else if (telStr.length() == 10) {
            return "(" + telStr.substring(0, 3) + ") " + telStr.substring(3, 6) + "-" + telStr.substring(6);
        }
        return telStr;
    }

}
