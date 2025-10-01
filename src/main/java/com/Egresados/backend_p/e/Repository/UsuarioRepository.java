package com.Egresados.backend_p.e.Repository;

import com.Egresados.backend_p.e.Entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {

}
