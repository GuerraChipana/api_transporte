package com.example.transporte.vehicular.api_transporte.usuarios.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserChangeCredentialRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserChangeStatusRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserCreateRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserResponse;
import com.example.transporte.vehicular.api_transporte.usuarios.models.dtos.UserUpdateRequest;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.RolUsuario;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse crearUsuario(UserCreateRequest request) {
        if (usuarioRepository.existsByDni(request.getDni())) {
            throw new NegocioException("El DNI ya se encuentra registrado", HttpStatus.CONFLICT);
        }
        if (usuarioRepository.existsByUsuario(request.getUsuario())) {
            throw new NegocioException("El nombre de usuario ya está en uso", HttpStatus.CONFLICT);
        }
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new NegocioException("El correo electrónico ya existe", HttpStatus.CONFLICT);
        }
        
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setAp_paterno(request.getApPaterno());
        usuario.setAp_materno(request.getApMaterno());
        usuario.setDni(request.getDni());
        usuario.setCorreo(request.getCorreo());
        usuario.setUsuario(request.getUsuario());
        usuario.setContrasena(passwordEncoder.encode(request.getContrasena()));
        usuario.setRol(RolUsuario.valueOf(request.getRol()));
        usuario.setEstado(1); 

        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }

    @Override
    public UserResponse actualizarUsuario(Long id, UserUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado", HttpStatus.NOT_FOUND));

        if (request.getUsuario() != null && !request.getUsuario().equals(usuario.getUsuario())) {
            if (usuarioRepository.existsByUsuario(request.getUsuario())) {
                throw new NegocioException("El nombre de usuario ya está en uso", HttpStatus.CONFLICT);
            }
            usuario.setUsuario(request.getUsuario());
        }

        if (request.getCorreo() != null && !request.getCorreo().equals(usuario.getCorreo())) {
            if (usuarioRepository.existsByCorreo(request.getCorreo())) {
                throw new NegocioException("El correo ya está en uso", HttpStatus.CONFLICT);
            }
            usuario.setCorreo(request.getCorreo());
        }

        usuario.setNombre(request.getNombre());
        usuario.setAp_paterno(request.getApPaterno());
        usuario.setAp_materno(request.getApMaterno());

        if (request.getRol() != null) {
            try {
                usuario.setRol(RolUsuario.valueOf(request.getRol()));
            } catch (IllegalArgumentException e) {
                throw new NegocioException("Rol no válido", HttpStatus.BAD_REQUEST);
            }
        }

        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }

    @Override
    public List<UserResponse> listarUsuarios() {
        return usuarioRepository.findAll().stream().map(UserResponse::new).toList();
    }

    @Override
    public UserResponse obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return new UserResponse(usuario);
    }

    @Override
    public UserResponse cambiarCredenciales(Long id, UserChangeCredentialRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getPassword_actual(), usuario.getContrasena()))
            throw new RuntimeException("Contraseña actual incorrecta");

        if (request.getUsuario() != null && !request.getUsuario().equals(usuario.getUsuario())) {
            if (usuarioRepository.existsByUsuario(request.getUsuario()))
                throw new RuntimeException("Usuario ya en uso");
            usuario.setUsuario(request.getUsuario());
        }

        if (request.getCorreo() != null && !request.getCorreo().equals(usuario.getCorreo())) {
            if (usuarioRepository.existsByCorreo(request.getCorreo()))
                throw new RuntimeException("Correo ya en uso");
            usuario.setCorreo(request.getCorreo());
        }

        if (request.getPassword_nueva() != null && !request.getPassword_nueva().isBlank()) {
            if (request.getPassword_nueva().equals(request.getPassword_actual()))
                throw new RuntimeException("La nueva contraseña no puede ser igual a la actual");
            if (!request.getPassword_nueva().equals(request.getConfirmacion_password()))
                throw new RuntimeException("Contraseña y confirmación no coinciden");
            usuario.setContrasena(passwordEncoder.encode(request.getPassword_nueva()));
        }

        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }

    @Override
    public UserResponse cambiarEstado(Long id, UserChangeStatusRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setEstado(request.getEstado());
        if (request.getEstado() == 0) {
            if (request.getDetalle_baja() == null || request.getDetalle_baja().isBlank())
                throw new RuntimeException("Debe ingresar un motivo de baja");
            usuario.setDetalle_baja(request.getDetalle_baja());
        } else {
            usuario.setDetalle_baja(null);
        }

        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }
}