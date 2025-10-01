package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.SimpleDTO.EgresadoSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.EmpleadorSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.EntidadSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.OrganismoSimpleDTO;
import com.Egresados.backend_p.e.DTO.UbicacionLaboralDTO;
import com.Egresados.backend_p.e.Entity.Egresado;
import com.Egresados.backend_p.e.Entity.Empleadores;
import com.Egresados.backend_p.e.Entity.Entidades;
import com.Egresados.backend_p.e.Entity.UbicacionLaboral;
import com.Egresados.backend_p.e.Repository.EgresadoRepository;
import com.Egresados.backend_p.e.Repository.EmpleadorRepository;
import com.Egresados.backend_p.e.Repository.EntidadRepository;
import com.Egresados.backend_p.e.Repository.UbicacionLaboralRepository;
import com.Egresados.backend_p.e.Utils.UbicacionLaboralCreateDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UbicacionLaboralService {

    @Autowired
    private UbicacionLaboralRepository ubicacionLaboralRepository;
    @Autowired
    private EmpleadorRepository empleadorRepository;
    @Autowired
    private EgresadoRepository egresadoRepository;
    @Autowired
    private EntidadRepository entidadRepository;

    public Optional<UbicacionLaboral> getULbyId(Long id) {
        return ubicacionLaboralRepository.findByIdWithEgresado(id);
    }

    public List<UbicacionLaboral> getUbicaionLaboralEgresado(String ciEgresado) {
        return ubicacionLaboralRepository.findByEgresadoCi(ciEgresado);
    }

    @Transactional
    public UbicacionLaboral saveUbicacionLaboral(UbicacionLaboralCreateDTO dto) {
        if (dto.getEgresadoCI() == null || dto.getEntidadSiglas() == null) {
            throw new RuntimeException("Egresado y Entidad son obligatorios");
        }

        // Buscar las entidades completas por sus claves
        Egresado egresado = egresadoRepository.findById(dto.getEgresadoCI())
                .orElseThrow(() -> new RuntimeException("Egresado no encontrado: " + dto.getEgresadoCI()));

        Entidades entidad = entidadRepository.findById(dto.getEntidadSiglas())
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada: " + dto.getEntidadSiglas()));

        // Crear la nueva ubicación laboral
        UbicacionLaboral ubicacionLaboral = new UbicacionLaboral();
        ubicacionLaboral.setEgresado(egresado);
        ubicacionLaboral.setEntidad(entidad);
        ubicacionLaboral.setAñoInicio(dto.getAñoInicio());
        ubicacionLaboral.setAñoFin(dto.getAñoFin());

        // Manejar empleadores
        if (dto.getEmpleadoresCIs() != null && !dto.getEmpleadoresCIs().isEmpty()) {
            Set<Empleadores> empleadoresManaged = new HashSet<>();
            for (String ci : dto.getEmpleadoresCIs()) {
                Empleadores empleador = empleadorRepository.findById(ci)
                        .orElseThrow(() -> new RuntimeException("Empleador no encontrado: " + ci));
                empleadoresManaged.add(empleador);
            }
            ubicacionLaboral.setEmpleadores(empleadoresManaged);
        }

        return ubicacionLaboralRepository.save(ubicacionLaboral);
    }

    @Transactional
    public UbicacionLaboral updateUbicacionLaboral(UbicacionLaboral ubicacionLaboral) {
        UbicacionLaboral existing = ubicacionLaboralRepository.findById(ubicacionLaboral.getId())
                .orElseThrow(() -> new RuntimeException("Ubicación Laboral no encontrada"));

        BeanUtils.copyProperties(ubicacionLaboral, existing,
                "id", "empleadores", "egresado", "entidad");

        existing.setAñoInicio(ubicacionLaboral.getAñoInicio());
        existing.setAñoFin(ubicacionLaboral.getAñoFin());

        if (ubicacionLaboral.getEmpleadores() != null && !ubicacionLaboral.getEmpleadores().isEmpty()) {
            Set<Empleadores> managedEmpleadores = new HashSet<>();
            for (Empleadores emp : ubicacionLaboral.getEmpleadores()) {
                Empleadores managedEmp = empleadorRepository.findById(emp.getCi())
                        .orElseThrow(() -> new RuntimeException("Empleador no encontrado " + emp.getCi()));
                managedEmpleadores.add(managedEmp);
            }
            existing.setEmpleadores(managedEmpleadores);
        } else {
            existing.getEmpleadores().clear();
        }

        return ubicacionLaboralRepository.save(existing);
    }

    public void deleteUbicacionLaboral(Long id) {
        ubicacionLaboralRepository.deleteById(id);
    }

    public UbicacionLaboralDTO toDTO(UbicacionLaboral ul) {
        if (ul == null) return null;

        UbicacionLaboralDTO dto = new UbicacionLaboralDTO();
        dto.setId(ul.getId());
        dto.setAñoInicio(ul.getAñoInicio());
        dto.setAñoFin(ul.getAñoFin());

        if (ul.getEgresado() != null) {
            EgresadoSimpleDTO egresadoDTO = new EgresadoSimpleDTO();
            egresadoDTO.setCi(ul.getEgresado().getCi());
            egresadoDTO.setNombre(ul.getEgresado().getNombre());
            dto.setEgresado(egresadoDTO);
        }

        if (ul.getEntidad() != null) {
            EntidadSimpleDTO entidadDTO = new EntidadSimpleDTO();
            entidadDTO.setSiglas(ul.getEntidad().getSiglas());
            entidadDTO.setNombre(ul.getEntidad().getNombre());
            entidadDTO.setTipoEntidad(ul.getEntidad().getTipoEntidad());

            if (ul.getEntidad().getOrganismo() != null) {
                OrganismoSimpleDTO organismoDTO = new OrganismoSimpleDTO();
                organismoDTO.setSiglas(ul.getEntidad().getOrganismo().getSiglas());
                organismoDTO.setNombre(ul.getEntidad().getOrganismo().getNombre());
                entidadDTO.setOrganismo(organismoDTO);
            }

            dto.setEntidad(entidadDTO);
        }

        if (ul.getEmpleadores() != null && !ul.getEmpleadores().isEmpty()) {
            Set<EmpleadorSimpleDTO> empleadorDTOs = ul.getEmpleadores().stream().map(emp -> {
                EmpleadorSimpleDTO dtoEmp = new EmpleadorSimpleDTO();
                dtoEmp.setCi(emp.getCi());
                dtoEmp.setNombre(emp.getNombre());
                return dtoEmp;
            }).collect(Collectors.toSet());
            dto.setEmpleadores(empleadorDTOs);
        }

        return dto;
    }

    public UbicacionLaboral fromDTO(UbicacionLaboralDTO dto) {
        if (dto == null) return null;

        UbicacionLaboral ul = new UbicacionLaboral();
        ul.setId(dto.getId());
        ul.setAñoInicio(dto.getAñoInicio());
        ul.setAñoFin(dto.getAñoFin());

        // For fromDTO, you might need to fetch the actual entities from the repository
        // based on the IDs in the DTOs, but this depends on your application logic

        return ul;
    }
}
