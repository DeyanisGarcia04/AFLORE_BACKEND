package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.EgresadoDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.CarreraSimpleDTO;
import com.Egresados.backend_p.e.DTO.SimpleDTO.MunicipioSimpleDTO;
import com.Egresados.backend_p.e.Entity.*;
import com.Egresados.backend_p.e.Repository.CarreraRepository;
import com.Egresados.backend_p.e.Repository.EgresadoRepository;
import com.Egresados.backend_p.e.Repository.MunicipioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EgresadoService {

    private static final Logger log = LoggerFactory.getLogger(EgresadoService.class);
    @Autowired
    private EgresadoRepository egresadoRepository;
    @Autowired
    private MunicipioRepository municipioRepository;
    @Autowired
    private CarreraRepository carreraRepository;

    public Optional<Egresado> getByCi(String ci) {
        return egresadoRepository.findById(ci);
    }

    public List<Egresado> findByCiContaining(String ciFragment) {
        return egresadoRepository.findByCiContaining(ciFragment);
    }

    public Optional<Egresado> findByCiWithRelations(String ci) {
        return egresadoRepository.findByCiWithRelations(ci)
                .map(egresado -> {
                    // Forzar la inicialización de las relaciones lazy
                    if (egresado.getCarrera() != null) {
                        egresado.getCarrera().getNombre(); // Esto fuerza la carga
                    }
                    if (egresado.getMunicipio() != null) {
                        egresado.getMunicipio().getNombre(); // Esto fuerza la carga
                    }
                    return egresado;
                });
    }

    public List<Egresado> findAllEgresados() {
        return egresadoRepository.findAllWithRelations();
    }

    @Transactional
    public Egresado saveEgresado(Egresado egresado) {
        log.info("Intentando guardar egresado con CI: {}", egresado.getCi());
        log.info("Total de egresados en BD: {}", egresadoRepository.count());

        if (egresadoRepository.existsById(egresado.getCi())) {
            log.error("Conflicto - CI ya existe: {}", egresado.getCi());
            throw new RuntimeException("El CI " + egresado.getCi() + " ya está registrado");
        }

        return egresadoRepository.save(egresado);
    }

    @Transactional
    public Egresado updateEgresado(String oldCI, Egresado updateEgresado) {
        oldCI = oldCI.trim();
        String newCI = updateEgresado.getCi().trim();

        if (newCI == null || !newCI.matches("\\d{11}")) {
            throw new RuntimeException("El CI debe tener 11 dígitos");
        }

        Egresado oldEgresado = egresadoRepository.findById(oldCI)
                .orElseThrow(() -> new RuntimeException("Egresado no encontrado"));

        // Obtener entidades gestionadas desde la base de datos
        Carrera managedCarrera = null;
        if (updateEgresado.getCarrera() != null && updateEgresado.getCarrera().getId() != null) {
            managedCarrera = carreraRepository.findById(updateEgresado.getCarrera().getId())
                    .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));
        }

        Municipio managedMunicipio = null;
        if (updateEgresado.getMunicipio() != null && updateEgresado.getMunicipio().getId() != null) {
            managedMunicipio = municipioRepository.findById(updateEgresado.getMunicipio().getId())
                    .orElseThrow(() -> new RuntimeException("Municipio no encontrado"));
        }

        if (oldCI.equals(newCI)) {
            oldEgresado.setNombre(updateEgresado.getNombre());
            oldEgresado.setCarrera(managedCarrera);
            oldEgresado.setMunicipio(managedMunicipio);
            oldEgresado.setAñoGraduacion(updateEgresado.getAñoGraduacion());
            oldEgresado.setCorreo(updateEgresado.getCorreo());
            oldEgresado.setTelefono(updateEgresado.getTelefono());
            oldEgresado.setSexo(updateEgresado.getSexo());
            oldEgresado.setDireccion(updateEgresado.getDireccion());

            return egresadoRepository.save(oldEgresado);
        } else {
            if (egresadoRepository.existsById(newCI)) {
                throw new RuntimeException("El CI " + newCI + " ya está en uso");
            }

            oldEgresado.setCi(newCI);
            oldEgresado.setNombre(updateEgresado.getNombre());
            oldEgresado.setCarrera(managedCarrera);
            oldEgresado.setMunicipio(managedMunicipio);
            oldEgresado.setAñoGraduacion(updateEgresado.getAñoGraduacion());
            oldEgresado.setCorreo(updateEgresado.getCorreo());
            oldEgresado.setTelefono(updateEgresado.getTelefono());
            oldEgresado.setSexo(updateEgresado.getSexo());
            oldEgresado.setDireccion(updateEgresado.getDireccion());

            return egresadoRepository.save(oldEgresado);
        }
    }

    public void deleteEgresado(String ci) {
        egresadoRepository.deleteById(ci);
    }

    public EgresadoDTO toDTO(Egresado egresado) {
        if (egresado == null) return null;

        EgresadoDTO dto = new EgresadoDTO();
        dto.setCi(egresado.getCi());
        dto.setNombre(egresado.getNombre());
        dto.setTelefono(egresado.getTelefono());
        dto.setCorreo(egresado.getCorreo());
        dto.setAñoGraduacion(egresado.getAñoGraduacion());
        dto.setSexo(egresado.getSexo());
        dto.setDireccion(egresado.getDireccion());
        dto.setCarrera(toCarreraSimpleDTO(egresado.getCarrera()));
        dto.setMunicipio(toMunicipioSimpleDTO(egresado.getMunicipio()));

        return dto;
    }

    private CarreraSimpleDTO toCarreraSimpleDTO(Carrera carrera) {
        if (carrera == null) return null;
        CarreraSimpleDTO dto = new CarreraSimpleDTO();
        dto.setId(carrera.getId());
        dto.setSiglas(carrera.getSiglas());
        dto.setNombre(carrera.getNombre());
        return dto;
    }

    private MunicipioSimpleDTO toMunicipioSimpleDTO(Municipio municipio) {
        if (municipio == null) return null;
        MunicipioSimpleDTO dto = new MunicipioSimpleDTO();
        dto.setId(municipio.getId());
        dto.setNombre(municipio.getNombre());
        return dto;
    }

    public Egresado fromDTO(EgresadoDTO dto) {
        if (dto == null) return null;

        Egresado egresado = new Egresado();
        egresado.setCi(dto.getCi());
        egresado.setNombre(dto.getNombre());
        egresado.setTelefono(dto.getTelefono());
        egresado.setCorreo(dto.getCorreo());
        egresado.setAñoGraduacion(dto.getAñoGraduacion());
        egresado.setSexo(dto.getSexo());
        egresado.setDireccion(dto.getDireccion());

        if (dto.getCarrera() != null && dto.getCarrera().getId() != null) {
            Carrera carrera = carreraRepository.findById(dto.getCarrera().getId())
                    .orElseThrow(() -> new RuntimeException("Carrera no encontrada"));
            egresado.setCarrera(carrera);
        }

        if (dto.getMunicipio() != null && dto.getMunicipio().getId() != null) {
            Municipio municipio = municipioRepository.findById(dto.getMunicipio().getId())
                    .orElseThrow(() -> new RuntimeException("Municipio no encontrado"));
            egresado.setMunicipio(municipio);
        }

        return egresado;
    }
}
