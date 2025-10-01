package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.SimpleDTO.TipoCursoSimpleDTO;
import com.Egresados.backend_p.e.DTO.TipoCursoDTO;
import com.Egresados.backend_p.e.Entity.Egresado;
import com.Egresados.backend_p.e.Entity.TipoCurso;
import com.Egresados.backend_p.e.Repository.TipoCursoRepository;
import com.Egresados.backend_p.e.Utils.IdAleatorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TipoCursoService {

    @Autowired
    private TipoCursoRepository tipoCursoRepository;
    private IdAleatorio idAleatorio = new IdAleatorio();

    public Optional<TipoCurso> getTCbyId(String id) {
        return tipoCursoRepository.findById(id);
    }

    public Optional<TipoCurso> getTCbySiglas(String siglas) {
        return tipoCursoRepository.findBySiglasIgnoreCase(siglas);
    }

    public List<TipoCursoSimpleDTO> getAllTCList() {
        return tipoCursoRepository.findAll()
                .stream()
                .map(this::toSimpleDTO)
                .collect(Collectors.toList());
    }

    public Optional<TipoCursoSimpleDTO> getTCbyIdDTO(String id) {
        return tipoCursoRepository.findById(id).map(this::toSimpleDTO);
    }

    public TipoCurso saveTC(TipoCurso MC) {
        if(tipoCursoRepository.existsBySiglas(MC.getSiglas())) {
            throw new RuntimeException("Las siglas " + MC.getSiglas() + " ya existen");
        }

        String nuevoId;
        do {
            nuevoId = idAleatorio.generarIdAleatorio();
        } while (tipoCursoRepository.existsById(nuevoId));

        MC.setId(nuevoId);
        return tipoCursoRepository.save(MC);
    }

    @Transactional
    public TipoCurso updateTC(String id, TipoCurso updateMC) {
        TipoCurso existing = tipoCursoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de curso no encontrado"));

        if(!existing.getSiglas().equals(updateMC.getSiglas()) &&
                tipoCursoRepository.existsBySiglas(updateMC.getSiglas())) {
            throw new RuntimeException("Las siglas " + updateMC.getSiglas() + " ya están en uso");
        }

        existing.setSiglas(updateMC.getSiglas());
        existing.setNombre(updateMC.getNombre());

        return tipoCursoRepository.save(existing);
    }

    public void deleteTC(String id) {
        tipoCursoRepository.deleteById(id);
    }

    public TipoCursoSimpleDTO toSimpleDTO(TipoCurso tipoCurso) {
        TipoCursoSimpleDTO dto = new TipoCursoSimpleDTO();
        dto.setId(tipoCurso.getId());
        dto.setSiglas(tipoCurso.getSiglas());
        dto.setNombre(tipoCurso.getNombre());
        return dto;
    }

    public TipoCurso fromSimpleDTO(TipoCursoSimpleDTO dto) {
        TipoCurso tipoCurso = new TipoCurso();
        tipoCurso.setId(dto.getId());
        tipoCurso.setSiglas(dto.getSiglas());
        tipoCurso.setNombre(dto.getNombre());
        return tipoCurso;
    }
}
