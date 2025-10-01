package com.Egresados.backend_p.e.Utils.LDAP;

import com.Egresados.backend_p.e.Entity.Facultad;
import lombok.Data;

@Data
public class UserResponse {
    private String username;
    private String role;
    private Facultad facultad;

    public UserResponse(String username, String role, Facultad facultad) {
        this.username = username;
        this.role = role;
        this.facultad = facultad;
    }
}
