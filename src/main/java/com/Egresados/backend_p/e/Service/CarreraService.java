package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.CarreraDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.FacultadSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.TipoCursoSimpleDTO;
import com.Egresados.backend_p.e.Entity.Carrera;
import com.Egresados.backend_p.e.Entity.Facultad;
import com.Egresados.backend_p.e.Entity.TipoCurso;
import com.Egresados.backend_p.e.Repository.CarreraRepository;
import com.Egresados.backend_p.e.Utils.IdAleatorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CarreraService {

    @Autowired
    private CarreraRepository carreraRepository;
    private IdAleatorio idAleatorio = new IdAleatorio();

    public List<CarreraDTO> getAllCarreras() {
        return carreraRepository.findAllWithFacultad()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<CarreraDTO> getCarreraById(String id) {
        return carreraRepository.findById(id)
                .map(this::toDTO);
    }

    public List<CarreraDTO> getCarrerasByFacultadWithoutRecursion(String facultadId) {
        return carreraRepository.findByFacultadId(facultadId)
                .stream()
                .map(carrera -> {
                    CarreraDTO dto = new CarreraDTO();
                    dto.setId(carrera.getId());
                    dto.setSiglas(carrera.getSiglas());
                    dto.setNombre(carrera.getNombre());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public CarreraDTO saveCarrera(CarreraDTO carreraDTO) {
        Carrera carrera = fromDTO(carreraDTO);
        String nuevoId;
        do {
            nuevoId = idAleatorio.generarIdAleatorio();
        } while (carreraRepository.existsById(nuevoId));

        carrera.setId(nuevoId);
        Carrera saved = carreraRepository.save(carrera);
        return toDTO(saved);
    }

    @Transactional
    public CarreraDTO updateCarrera(String id, CarreraDTO updateDTO) {
        Carrera existingCarrera = carreraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));

        existingCarrera.setSiglas(updateDTO.getSiglas());
        existingCarrera.setNombre(updateDTO.getNombre());
        existingCarrera.setFacultad(updateDTO.getFacultad() != null ? fromFacultadSimpleDTO(updateDTO.getFacultad()) : null);
        existingCarrera.setTipoCurso(updateDTO.getTipoCurso() != null ? fromTipoCursoSimpleDTO(updateDTO.getTipoCurso()) : null);

        Carrera updated = carreraRepository.save(existingCarrera);
        return toDTO(updated);
    }

    public void deleteCarrera(String id) {
        carreraRepository.deleteById(id);
    }

    private CarreraDTO toDTO(Carrera carrera) {
        CarreraDTO dto = new CarreraDTO();
        dto.setId(carrera.getId());
        dto.setSiglas(carrera.getSiglas());
        dto.setNombre(carrera.getNombre());

        if (carrera.getFacultad() != null) {
            FacultadSimpleDTO facultadDTO = new FacultadSimpleDTO();
            facultadDTO.setId(carrera.getFacultad().getId());
            facultadDTO.setSiglas(carrera.getFacultad().getSiglas());
            facultadDTO.setNombre(carrera.getFacultad().getNombre());
            dto.setFacultad(facultadDTO);
        }

        if (carrera.getTipoCurso() != null) {
            TipoCursoSimpleDTO tipoCursoDTO = new TipoCursoSimpleDTO();
            tipoCursoDTO.setId(carrera.getTipoCurso().getId());
            tipoCursoDTO.setSiglas(carrera.getTipoCurso().getSiglas());
            tipoCursoDTO.setNombre(carrera.getTipoCurso().getNombre());
            dto.setTipoCurso(tipoCursoDTO);
        }

        return dto;
    }

    private Carrera fromDTO(CarreraDTO dto) {
        Carrera carrera = new Carrera();
        carrera.setSiglas(dto.getSiglas());
        carrera.setNombre(dto.getNombre());
        carrera.setFacultad(fromFacultadSimpleDTO(dto.getFacultad()));
        carrera.setTipoCurso(fromTipoCursoSimpleDTO(dto.getTipoCurso()));
        return carrera;
    }

    private Facultad fromFacultadSimpleDTO(FacultadSimpleDTO dto) {
        if (dto == null) {
            return null;
        }
        Facultad facultad = new Facultad();
        facultad.setId(dto.getId());
        facultad.setSiglas(dto.getSiglas());
        facultad.setNombre(dto.getNombre());
        return facultad;
    }

    private TipoCurso fromTipoCursoSimpleDTO(TipoCursoSimpleDTO dto) {
        if (dto == null) {
            return null;
        }
        TipoCurso tipoCurso = new TipoCurso();
        tipoCurso.setId(dto.getId());
        tipoCurso.setSiglas(dto.getSiglas());
        tipoCurso.setNombre(dto.getNombre());
        return tipoCurso;
    }
}
