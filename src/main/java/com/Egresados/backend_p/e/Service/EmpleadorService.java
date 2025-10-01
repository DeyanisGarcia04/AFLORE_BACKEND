package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.EmpleadorDTO;
import com.Egresados.backend_p.e.DTO.EntidadDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.EntidadSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.OrganismoSimpleDTO;
import com.Egresados.backend_p.e.Entity.Empleadores;
import com.Egresados.backend_p.e.Entity.Entidades;
import com.Egresados.backend_p.e.Entity.UbicacionLaboral;
import com.Egresados.backend_p.e.Repository.EmpleadorRepository;
import com.Egresados.backend_p.e.Repository.EntidadRepository;
import com.Egresados.backend_p.e.Repository.UbicacionLaboralRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmpleadorService {

    @Autowired
    private EmpleadorRepository empleadorRepository;
    @Autowired
    private EntidadRepository entidadRepository;
    @Autowired
    private UbicacionLaboralRepository ubicacionLaboralRepository;

    public Optional<Empleadores> getEmpleadorByCi(String ci) {
        return empleadorRepository.findById(ci);
    }

    public List<Empleadores> getAllEmpleadores() {
        return empleadorRepository.findAllWithEntidades();
    }

    public List<Empleadores> getEmpleadoresFiltrados(String entSiglas) {
        if (entSiglas == null || entSiglas.isEmpty()) {
            return Collections.emptyList();
        }
        return empleadorRepository.findByEntidadesSiglas(entSiglas);
    }

    @Transactional
    public Empleadores saveEmpleador(Empleadores empleador) {
        if(empleador.getCi() == null || !empleador.getCi().matches("\\d{11}")) {
            throw new RuntimeException("El CI debe tener 11 dígitos");
        }
        if(empleadorRepository.existsById(empleador.getCi())) {
            throw new RuntimeException("El CI " + empleador.getCi() + " ya existe");
        }
        Set<Entidades> entidadesCompletas = new HashSet<>();
        for (Entidades entidad : empleador.getEntidades()) {
            Entidades entidadCompleta = entidadRepository.findById(entidad.getSiglas())
                    .orElseThrow(() -> new RuntimeException("Entidad no encontrada: " + entidad.getSiglas()));
            entidadesCompletas.add(entidadCompleta);
        }
        empleador.setEntidades(entidadesCompletas);
        return empleadorRepository.save(empleador);
    }

    @Transactional
    public Empleadores updateEmpleador(String oldCI, Empleadores updatedEmpleador) {
        if(updatedEmpleador.getCi() == null || !updatedEmpleador.getCi().matches("\\d{11}")) {
            throw new RuntimeException("El CI debe tener exactamente 11 dígitos numéricos");
        }

        Empleadores existing = empleadorRepository.findById(oldCI)
                .orElseThrow(() -> new RuntimeException("Empleador no encontrado"));

        // Handle CI change
        if(!oldCI.equals(updatedEmpleador.getCi())) {
            if(empleadorRepository.existsById(updatedEmpleador.getCi())) {
                throw new RuntimeException("El carnet de identidad " + updatedEmpleador.getCi() + " ya está en uso");
            }

            // Create a new empleador with the new CI
            Empleadores newEmpleador = new Empleadores();
            newEmpleador.setCi(updatedEmpleador.getCi());
            newEmpleador.setNombre(updatedEmpleador.getNombre());
            newEmpleador.setTelefono(updatedEmpleador.getTelefono());
            newEmpleador.setCorreo(updatedEmpleador.getCorreo());
            newEmpleador.setExperienciaLaboral(updatedEmpleador.getExperienciaLaboral());
            newEmpleador.setSexo(updatedEmpleador.getSexo());
            newEmpleador.setNivelEscolar(updatedEmpleador.getNivelEscolar());
            newEmpleador.setCategoriaOcupacional(updatedEmpleador.getCategoriaOcupacional());

            // Handle entidades
            Set<Entidades> nuevasEntidades = new HashSet<>();
            if (updatedEmpleador.getEntidades() != null) {
                for (Entidades entidad : updatedEmpleador.getEntidades()) {
                    Entidades entidadCompleta = entidadRepository.findById(entidad.getSiglas())
                            .orElseThrow(() -> new RuntimeException("Entidad no encontrada: " + entidad.getSiglas()));
                    nuevasEntidades.add(entidadCompleta);
                }
            }
            newEmpleador.setEntidades(nuevasEntidades);

            // Save the new empleador and delete the old one
            Empleadores saved = empleadorRepository.save(newEmpleador);
            empleadorRepository.delete(existing);
            return saved;
        } else {
            // Update existing empleador
            existing.setNombre(updatedEmpleador.getNombre());
            existing.setTelefono(updatedEmpleador.getTelefono());
            existing.setCorreo(updatedEmpleador.getCorreo());
            existing.setExperienciaLaboral(updatedEmpleador.getExperienciaLaboral());
            existing.setSexo(updatedEmpleador.getSexo());
            existing.setNivelEscolar(updatedEmpleador.getNivelEscolar());
            existing.setCategoriaOcupacional(updatedEmpleador.getCategoriaOcupacional());

            // Handle entidades
            Set<Entidades> nuevasEntidades = new HashSet<>();
            if (updatedEmpleador.getEntidades() != null) {
                for (Entidades entidad : updatedEmpleador.getEntidades()) {
                    Entidades entidadCompleta = entidadRepository.findById(entidad.getSiglas())
                            .orElseThrow(() -> new RuntimeException("Entidad no encontrada: " + entidad.getSiglas()));
                    nuevasEntidades.add(entidadCompleta);
                }
            }

            // Update entidades relationships
            for (Entidades entidad : existing.getEntidades()) {
                if (!nuevasEntidades.contains(entidad)) {
                    entidad.getEmpleadores().remove(existing);
                }
            }

            for (Entidades entidad : nuevasEntidades) {
                if (!existing.getEntidades().contains(entidad)) {
                    entidad.getEmpleadores().add(existing);
                }
            }

            existing.setEntidades(nuevasEntidades);
            return empleadorRepository.save(existing);
        }
    }

    @Transactional
    public void deleteEmpleador(String ci) {
        Empleadores empleador = empleadorRepository.findById(ci)
                .orElseThrow(() -> new RuntimeException("Empleador no encontrado"));

        for (Entidades entidad : new HashSet<>(empleador.getEntidades())) {
            entidad.getEmpleadores().remove(empleador);
        }
        empleador.getEntidades().clear();

        empleadorRepository.delete(empleador);
    }

    public EmpleadorDTO toDTO(Empleadores empleador) {
        if (empleador == null) return null;

        EmpleadorDTO dto = new EmpleadorDTO();
        dto.setCi(empleador.getCi());
        dto.setNombre(empleador.getNombre());
        dto.setTelefono(empleador.getTelefono());
        dto.setCorreo(empleador.getCorreo());
        dto.setExperienciaLaboral(empleador.getExperienciaLaboral());
        dto.setSexo(empleador.getSexo());
        dto.setNivelEscolar(empleador.getNivelEscolar());
        dto.setCategoriaOcupacional(empleador.getCategoriaOcupacional());

        if (empleador.getEntidades() != null) {
            Set<EntidadSimpleDTO> entidadDTOs = empleador.getEntidades().stream()
                    .map(entidad -> {
                        EntidadSimpleDTO simpleDTO = new EntidadSimpleDTO();
                        simpleDTO.setSiglas(entidad.getSiglas());
                        simpleDTO.setNombre(entidad.getNombre());
                        simpleDTO.setTipoEntidad(entidad.getTipoEntidad());

                        if (entidad.getOrganismo() != null) {
                            OrganismoSimpleDTO orgDTO = new OrganismoSimpleDTO();
                            orgDTO.setSiglas(entidad.getOrganismo().getSiglas());
                            orgDTO.setNombre(entidad.getOrganismo().getNombre());
                            simpleDTO.setOrganismo(orgDTO);
                        }

                        return simpleDTO;
                    }).collect(Collectors.toSet());
            dto.setEntidades(entidadDTOs);
        }
        return dto;
    }

    public Empleadores fromDTO(EmpleadorDTO dto) {
        if (dto == null) return null;
        Empleadores empleador = new Empleadores();
        empleador.setCi(dto.getCi());
        empleador.setNombre(dto.getNombre());
        empleador.setTelefono(dto.getTelefono());
        empleador.setCorreo(dto.getCorreo());
        empleador.setExperienciaLaboral(dto.getExperienciaLaboral());
        empleador.setSexo(dto.getSexo());
        empleador.setNivelEscolar(dto.getNivelEscolar());
        empleador.setCategoriaOcupacional(dto.getCategoriaOcupacional());

        if (dto.getEntidades() != null) {
            Set<Entidades> entidades = new HashSet<>();
            for (EntidadSimpleDTO simpleDTO : dto.getEntidades()) {
                Entidades entidad = new Entidades();
                entidad.setSiglas(simpleDTO.getSiglas());
                entidad.setNombre(simpleDTO.getNombre());
                entidad.setTipoEntidad(simpleDTO.getTipoEntidad());
                entidades.add(entidad);
            }
            empleador.setEntidades(entidades);
        }
        return empleador;
    }
}
