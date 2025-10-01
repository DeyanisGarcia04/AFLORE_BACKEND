package com.Egresados.backend_p.e.Service;

import com.Egresados.backend_p.e.DTO.SimpleDTO.FacultadSimpleDTO;
import com.Egresados.backend_p.e.DTO.UsuarioDTO;
import com.Egresados.backend_p.e.Entity.Facultad;
import com.Egresados.backend_p.e.Entity.Usuario;
import com.Egresados.backend_p.e.Repository.FacultadRepository;
import com.Egresados.backend_p.e.Repository.UsuarioRepository;
import com.Egresados.backend_p.e.Utils.Enum.Roles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private FacultadRepository facultadRepository;

    public List<UsuarioDTO> findUsuariosDTO() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        return usuarios.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Usuario findByUsername(String username) {
        return usuarioRepository.findById(username).orElse(null);
    }

    @Transactional
    public Usuario asignarRol(Usuario usuarioAsignado) {
        if (usuarioAsignado.getFacultad() == null ||
                usuarioAsignado.getFacultad().getId() == null) {
            throw new RuntimeException("Debe especificar una facultad válida");
        }
        String facultadId = usuarioAsignado.getFacultad().getId();
        Facultad facultad = facultadRepository.findById(facultadId)
                .orElseThrow(() -> new RuntimeException("Facultad no encontrada: " + facultadId));

        if (usuarioRepository.existsById(usuarioAsignado.getUsuario())) {
            Usuario existing = usuarioRepository.findById(usuarioAsignado.getUsuario())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            existing.setRol(Roles.valueOf(usuarioAsignado.getRol().name())); // if rol is enum or convert properly
            existing.setFacultad(facultad);
            return usuarioRepository.save(existing);
        } else {
            Usuario newUsuario = new Usuario();
            newUsuario.setUsuario(usuarioAsignado.getUsuario());
            newUsuario.setRol(Roles.valueOf(usuarioAsignado.getRol().name()));
            newUsuario.setFacultad(facultad);
            return usuarioRepository.save(newUsuario);
        }
    }

    public UsuarioDTO toDTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setUsuario(usuario.getUsuario());
        dto.setRol(usuario.getRol().getSimpleName());
        if (usuario.getFacultad() != null) {
            dto.setFacultad(facultadToDTO(usuario.getFacultad()));
        }
        return dto;
    }

    public FacultadSimpleDTO facultadToDTO(Facultad facultad) {
        if (facultad == null) return null;
        return new FacultadSimpleDTO(facultad.getId(), facultad.getSiglas(), facultad.getNombre());
    }

    public Usuario fromDTO(UsuarioDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setUsuario(dto.getUsuario());

        String roleName = dto.getRol().startsWith("ROLE_") ? dto.getRol() : "ROLE_" + dto.getRol();
        usuario.setRol(Roles.valueOf(roleName.toUpperCase()));

        if (dto.getFacultad() != null) {
            Facultad facultad = new Facultad();
            facultad.setId(dto.getFacultad().getId());
            facultad.setSiglas(dto.getFacultad().getSiglas());
            facultad.setNombre(dto.getFacultad().getNombre());
            usuario.setFacultad(facultad);
        }
        return usuario;
    }

}
