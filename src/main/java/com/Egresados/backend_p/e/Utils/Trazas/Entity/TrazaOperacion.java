package com.Egresados.backend_p.e.Utils.Trazas.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Data
@Table(name = "trazas_operaciones")
public class TrazaOperacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String usuario;
    private String tipoOperacion;
    private String entidadAfectada;
    private String identificadorEntidad;
    private LocalDateTime fechaHora;
    private String ipOrigen;

}
