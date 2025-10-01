package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.OrganismoDTO;
import com.Egresados.backend_p.e.Entity.Entidades;
import com.Egresados.backend_p.e.Entity.Organismo;
import com.Egresados.backend_p.e.Repository.EntidadRepository;
import com.Egresados.backend_p.e.Repository.OrganismoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrganismoService {

    @Autowired
    OrganismoRepository organismoRepository;
    @Autowired
    EntidadRepository entidadRepository;

    public Optional<Organismo> getOrganismoBySiglas(String siglas) {
        return organismoRepository.findById(siglas);
    }

    public List<Organismo> getAllOrganismos() {
        return organismoRepository.findAll();
    }

    public Organismo saveOrganismo(Organismo organismo) {
        if(organismoRepository.existsById(organismo.getSiglas())){
            throw new RuntimeException("El organismo ya existe con las siglas " + organismo.getSiglas());
        }
        return organismoRepository.save(organismo);
    }

    @Transactional
    public Organismo updateOrganismo(String oldSiglas, Organismo updateOrganismo) {
        if (!oldSiglas.equals(updateOrganismo.getSiglas())) {
            if(organismoRepository.existsById(updateOrganismo.getSiglas())) {
                throw new RuntimeException("Las siglas " + updateOrganismo.getSiglas() + " ya están en uso");
            }

            // Create a new organismo with the new siglas
            Organismo newOrganismo = new Organismo();
            newOrganismo.setSiglas(updateOrganismo.getSiglas());
            newOrganismo.setNombre(updateOrganismo.getNombre());

            // Save the new organismo and delete the old one
            Organismo saved = organismoRepository.save(newOrganismo);
            organismoRepository.deleteById(oldSiglas);
            return saved;
        } else {
            Organismo existing = organismoRepository.findById(oldSiglas)
                    .orElseThrow(() -> new RuntimeException("Organismo no encontrado"));
            existing.setNombre(updateOrganismo.getNombre());
            return organismoRepository.save(existing);
        }
    }

    public void deleteOrganismo(String siglas) {
        organismoRepository.deleteById(siglas);
    }

    public OrganismoDTO toDTO(Organismo organismo) {
        OrganismoDTO dto = new OrganismoDTO();
        dto.setSiglas(organismo.getSiglas());
        dto.setNombre(organismo.getNombre());
        return dto;
    }

    public Organismo fromDTO(OrganismoDTO dto) {
        Organismo organismo = new Organismo();
        organismo.setSiglas(dto.getSiglas());
        organismo.setNombre(dto.getNombre());
        return organismo;
    }
}
