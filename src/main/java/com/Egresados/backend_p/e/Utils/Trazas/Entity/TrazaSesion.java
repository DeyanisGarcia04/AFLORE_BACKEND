package com.Egresados.backend_p.e.Utils.Trazas.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Data
@Table(name = "trazas_sesion")
public class TrazaSesion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "tipo_evento", nullable = false)
    private String tipoEvento;  // LOGIN, LOGOUT, TOKEN_EXPIRED, LOGIN_FAILED, GUEST_LOGIN, etc.

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "detalles", length = 1000)
    private String detalles; // Información adicional (IP, navegador, etc.)

    // Constructores
    public TrazaSesion() {}

    public TrazaSesion(String username, String tipoEvento, String detalles) {
        this.username = username;
        this.tipoEvento = tipoEvento;
        this.fechaHora = LocalDateTime.now();
        this.detalles = detalles;
    }

}
