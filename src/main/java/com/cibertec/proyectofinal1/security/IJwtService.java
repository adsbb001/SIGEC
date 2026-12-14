package com.cibertec.proyectofinal1.security;

public interface IJwtService {

    String generarToken(Integer id, String username, String rol, String nombre);

    String extraerUsername(String token);
}
