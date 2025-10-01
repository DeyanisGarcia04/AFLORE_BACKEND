package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.EntidadDTO;
import com.Egresados.backend_p.e.DTO.OrganismoDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.OrganismoSimpleDTO;
import com.Egresados.backend_p.e.Entity.Empleadores;
import com.Egresados.backend_p.e.Entity.Entidades;
import com.Egresados.backend_p.e.Entity.Organismo;
import com.Egresados.backend_p.e.Entity.UbicacionLaboral;
import com.Egresados.backend_p.e.Repository.EmpleadorRepository;
import com.Egresados.backend_p.e.Repository.EntidadRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class EntidadService {

    @Autowired
    private EntidadRepository entidadRepository;

    public List<Entidades> getAllEntidades() {
        return entidadRepository.findAllWithOrganismo();
    }

    public List<Entidades> getEntidadesFiltradas(String orgSiglas, String tipoEntidad) {
        return entidadRepository.findByOrganismoSiglasAndTipoEntidad(orgSiglas, tipoEntidad);
    }

    public Optional<Entidades> getEntidadBySiglas(String siglas) {
        return entidadRepository.findById(siglas);
    }

    public Entidades saveEntidad(Entidades entidad) {
        if(entidadRepository.existsById(entidad.getSiglas())) {
            throw new RuntimeException("Las siglas "+ entidad.getSiglas() + " ya existen");
        }
        return entidadRepository.save(entidad);
    }

    @Transactional
    public Entidades updateEntidad(String oldSiglas, Entidades updatedEntidad) {
        if(updatedEntidad.getSiglas() == null || updatedEntidad.getSiglas().isEmpty()) {
            throw new RuntimeException("Las siglas son obligatorias");
        }

        Entidades existing = entidadRepository.findById(oldSiglas)
                .orElseThrow(() -> new RuntimeException("Entidad no encontrada"));

        // Handle siglas change
        if(!oldSiglas.equals(updatedEntidad.getSiglas())) {
            if(entidadRepository.existsById(updatedEntidad.getSiglas())) {
                throw new RuntimeException("Las siglas " + updatedEntidad.getSiglas() + " ya están en uso");
            }

            // Create a new entity with the new siglas
            Entidades newEntidad = new Entidades();
            newEntidad.setSiglas(updatedEntidad.getSiglas());
            newEntidad.setNombre(updatedEntidad.getNombre());
            newEntidad.setTipoEntidad(updatedEntidad.getTipoEntidad());
            newEntidad.setOrganismo(updatedEntidad.getOrganismo());

            // Save the new entity and delete the old one
            Entidades saved = entidadRepository.save(newEntidad);
            entidadRepository.delete(existing);
            return saved;
        } else {
            // Update existing entity
            existing.setNombre(updatedEntidad.getNombre());
            existing.setTipoEntidad(updatedEntidad.getTipoEntidad());
            existing.setOrganismo(updatedEntidad.getOrganismo());

            return entidadRepository.save(existing);
        }
    }

    public void deleteEntidad(String siglas) {
        entidadRepository.deleteById(siglas);
    }

    public EntidadDTO toDTO(Entidades entidad) {
        if (entidad == null) return null;

        EntidadDTO dto = new EntidadDTO();
        dto.setSiglas(entidad.getSiglas());
        dto.setNombre(entidad.getNombre());
        dto.setTipoEntidad(entidad.getTipoEntidad());

        if (entidad.getOrganismo() != null) {
            OrganismoSimpleDTO organismoSimpleDTO = new OrganismoSimpleDTO();
            organismoSimpleDTO.setSiglas(entidad.getOrganismo().getSiglas());
            organismoSimpleDTO.setNombre(entidad.getOrganismo().getNombre());
            dto.setOrganismo(organismoSimpleDTO);
        }
        return dto;
    }

    public Entidades fromDTO(EntidadDTO dto) {
        if (dto == null) return null;
        Entidades entidad = new Entidades();
        entidad.setSiglas(dto.getSiglas());
        entidad.setNombre(dto.getNombre());
        entidad.setTipoEntidad(dto.getTipoEntidad());

        if (dto.getOrganismo() != null) {
            Organismo organismo = new Organismo();
            organismo.setSiglas(dto.getOrganismo().getSiglas());
            organismo.setNombre(dto.getOrganismo().getNombre());
            entidad.setOrganismo(organismo);
        }
        return entidad;
    }
}
