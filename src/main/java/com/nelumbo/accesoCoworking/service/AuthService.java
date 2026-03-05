package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.LoginRequest;
import com.nelumbo.accesoCoworking.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
