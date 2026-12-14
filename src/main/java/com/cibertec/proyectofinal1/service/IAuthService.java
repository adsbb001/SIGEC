package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.LoginRequest;
import com.cibertec.proyectofinal1.dto.response.LoginResponse;

public interface IAuthService {

    LoginResponse login(LoginRequest request);
}
