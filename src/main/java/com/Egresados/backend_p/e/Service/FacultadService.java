package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.FacultadDTO;
import com.Egresados.backend_p.e.Entity.Facultad;
import com.Egresados.backend_p.e.Repository.FacultadRepository;
import com.Egresados.backend_p.e.Utils.IdAleatorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FacultadService {

    @Autowired
    private FacultadRepository facultadRepository;
    private IdAleatorio idAleatorio = new IdAleatorio();

    public Optional<Facultad> getFacultadById(String id) {
        return facultadRepository.findById(id);
    }

    public List<FacultadDTO> getAllFacultadList() {
        List<Facultad> facultades = facultadRepository.findAllByOrderByNombre();
        return facultades.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public Facultad saveFacultad(Facultad facultad) {
        String nuevoId;
        do {
            nuevoId = idAleatorio.generarIdAleatorio();
        } while (facultadRepository.existsById(nuevoId));

        facultad.setId(nuevoId);
        return facultadRepository.save(facultad);
    }

    @Transactional
    public Facultad updateFacultad(Facultad updateFacultad) {
        return facultadRepository.save(updateFacultad);
    }

    public void deleteFacultad(String id) {
        facultadRepository.deleteById(id);
    }

    public FacultadDTO toDTO(Facultad facultad) {
        FacultadDTO dto = new FacultadDTO();
        dto.setId(facultad.getId());
        dto.setSiglas(facultad.getSiglas());
        dto.setNombre(facultad.getNombre());
        return dto;
    }

    public Facultad fromDTO(FacultadDTO dto) {
        Facultad facultad = new Facultad();
        facultad.setId(dto.getId());
        facultad.setSiglas(dto.getSiglas());
        facultad.setNombre(dto.getNombre());
        return facultad;
    }

}
