package com.Egresados.backend_p.e.Utils.Enum;

public enum Roles {

    ROLE_ADMINISTRADOR,
    ROLE_SECRETARIA,
    ROLE_VISITANTE,
    ROLE_EGRESADO,
    ROLE_EMPLEADOR;

    public String getSimpleName() {
        return this.name().replace("ROLE_", "");
    }
}
