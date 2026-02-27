package com.example.transporte.vehicular.api_transporte.usuarios.service;

import java.util.List;

import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserChangeCredentialRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserChangeStatusRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserCreateRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserResponse;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserUpdateRequest;

public interface UsuarioService {

    // Crear usuario
    UserResponse crearUsuario(UserCreateRequest request);

    // Listar usuarios
    List<UserResponse> listarUsuarios();

    // Obtener usuario por ID
    UserResponse obtenerPorId(Long id);

    // Cambiar las credenciales (correo, usuario, contraseña)
    UserResponse cambiarCredenciales(Long id, UserChangeCredentialRequest request);

    // Cambiar estado (activo / inactivo)
    UserResponse cambiarEstado(Long id, UserChangeStatusRequest request);

    // Actualizar usuario general
    UserResponse actualizarUsuario(Long id, UserUpdateRequest request);
}
