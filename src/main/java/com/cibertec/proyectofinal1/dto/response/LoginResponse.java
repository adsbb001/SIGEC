package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.Rol;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginResponse {

    private Integer id;
    private String token;
    private String username;
    private Rol rol;
    private String nombre;
}
