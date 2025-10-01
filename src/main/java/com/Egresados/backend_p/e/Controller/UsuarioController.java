package com.Egresados.backend_p.e.Controller;

import com.Egresados.backend_p.e.DTO.SimpleDTO.FacultadSimpleDTO;
import com.Egresados.backend_p.e.DTO.UsuarioDTO;
import com.Egresados.backend_p.e.Entity.Usuario;
import com.Egresados.backend_p.e.Repository.UsuarioRepository;
import com.Egresados.backend_p.e.Service.UsuarioService;
import com.Egresados.backend_p.e.Utils.Trazas.TrazaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("egresados/usuario")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private TrazaService trazaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/listar")
    public ResponseEntity<List<UsuarioDTO>> listarUsuarios() {
        List<UsuarioDTO> usuariosDTO = usuarioService.findUsuariosDTO();
        return ResponseEntity.ok(usuariosDTO);
    }

    @PostMapping("/asignarRol")
    public ResponseEntity<?> asignarRol(@RequestBody UsuarioDTO usuarioDTO) {
        try {
            if (usuarioDTO.getUsuario() == null || usuarioDTO.getUsuario().isEmpty()) {
                return ResponseEntity.badRequest().body("El nombre de usuario es obligatorio");
            }
            if (usuarioDTO.getRol() == null || usuarioDTO.getRol().isEmpty()) {
                return ResponseEntity.badRequest().body("El rol es obligatorio");
            }
            if (usuarioDTO.getFacultad() == null || usuarioDTO.getFacultad().getId() == null) {
                return ResponseEntity.badRequest().body("La facultad es obligatoria");
            }

            Usuario usuario = usuarioService.fromDTO(usuarioDTO);
            Usuario savedUsuario = usuarioService.asignarRol(usuario);

            trazaService.registrarAsignacionRolUsuario(
                    trazaService.obtenerUsuarioActual(),
                    "Usuario",
                    savedUsuario.getUsuario()
            );

            return ResponseEntity.ok(usuarioService.toDTO(savedUsuario));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno del servidor: " + e.getMessage());
        }
    }

    @GetMapping("/facultad-actual")
    public ResponseEntity<?> obtenerFacultadActual() {
        try {
            String username = trazaService.obtenerUsuarioActual();
            Usuario usuario = usuarioService.findByUsername(username);

            if (usuario != null && usuario.getFacultad() != null) {
                FacultadSimpleDTO facultadDTO = usuarioService.facultadToDTO(usuario.getFacultad());
                return ResponseEntity.ok(facultadDTO);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Facultad no encontrada");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener la facultad: " + e.getMessage());
        }
    }
}
