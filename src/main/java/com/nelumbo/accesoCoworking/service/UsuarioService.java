package com.nelumbo.accesoCoworking.service;

import com.nelumbo.accesoCoworking.dto.CreateOperadorRequest;
import com.nelumbo.accesoCoworking.dto.UsuarioResponse;

import java.util.List;

public interface UsuarioService {
    UsuarioResponse crearOperador(CreateOperadorRequest request);
    List<UsuarioResponse> listarOperadores();
}
