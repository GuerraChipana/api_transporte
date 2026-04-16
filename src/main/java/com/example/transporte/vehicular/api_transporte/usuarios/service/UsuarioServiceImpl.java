package com.example.transporte.vehicular.api_transporte.usuarios.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.auth.security.UserDetailsImpl;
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
public class UsuarioServiceImpl implements UsuarioService, UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // ─── Crear ────────────────────────────────────────────────────────────────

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
        usuario.setProvider("local");
        usuario.setEmailVerificado(false);
        usuario.setTwoFactorMethod("ninguno");

        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }

    // ─── Listar ───────────────────────────────────────────────────────────────

    @Override
    public List<UserResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(UserResponse::new)
                .toList();
    }

    // ─── Obtener por ID ───────────────────────────────────────────────────────

    @Override
    public UserResponse obtenerPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NegocioException(
                        "Usuario no encontrado con id: " + id, HttpStatus.NOT_FOUND));
        return new UserResponse(usuario);
    }

    // ─── Actualizar datos generales ───────────────────────────────────────────

    @Override
    public UserResponse actualizarUsuario(Long id, UserUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NegocioException(
                        "Usuario no encontrado con id: " + id, HttpStatus.NOT_FOUND));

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

        if (request.getNombre() != null) {
            usuario.setNombre(request.getNombre());
        }
        if (request.getApPaterno() != null) {
            usuario.setAp_paterno(request.getApPaterno());
        }
        if (request.getApMaterno() != null) {
            usuario.setAp_materno(request.getApMaterno());
        }

        if (request.getRol() != null) {
            try {
                usuario.setRol(RolUsuario.valueOf(request.getRol()));
            } catch (IllegalArgumentException e) {
                throw new NegocioException(
                        "Rol no válido: " + request.getRol(), HttpStatus.BAD_REQUEST);
            }
        }

        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }

    // ─── Cambiar credenciales propias (correo, usuario, contraseña) ───────────

    @Override
    public UserResponse cambiarCredenciales(Long id, UserChangeCredentialRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NegocioException(
                        "Usuario no encontrado con id: " + id, HttpStatus.NOT_FOUND));

        // Los usuarios de Google que aún no tienen contraseña local no pueden usar este endpoint
        if (usuario.getContrasena() == null) {
            throw new NegocioException(
                    "Tu cuenta usa Google para iniciar sesión. Establece una contraseña primero.",
                    HttpStatus.BAD_REQUEST);
        }

        if (!passwordEncoder.matches(request.getPassword_actual(), usuario.getContrasena())) {
            throw new NegocioException("La contraseña actual es incorrecta", HttpStatus.UNAUTHORIZED);
        }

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

        if (request.getPassword_nueva() != null && !request.getPassword_nueva().isBlank()) {
            if (request.getPassword_nueva().equals(request.getPassword_actual())) {
                throw new NegocioException(
                        "La nueva contraseña no puede ser igual a la actual", HttpStatus.BAD_REQUEST);
            }
            if (!request.getPassword_nueva().equals(request.getConfirmacion_password())) {
                throw new NegocioException(
                        "La contraseña nueva y la confirmación no coinciden", HttpStatus.BAD_REQUEST);
            }
            usuario.setContrasena(passwordEncoder.encode(request.getPassword_nueva()));
        }

        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }

    // ─── Cambiar estado (dar de alta / baja) ──────────────────────────────────

    @Override
    public UserResponse cambiarEstado(Long id, UserChangeStatusRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new NegocioException(
                        "Usuario no encontrado con id: " + id, HttpStatus.NOT_FOUND));

        if (request.getEstado() == 0) {
            if (request.getDetalle_baja() == null || request.getDetalle_baja().isBlank()) {
                throw new NegocioException(
                        "Debe ingresar el motivo de baja", HttpStatus.BAD_REQUEST);
            }
            usuario.setDetalle_baja(request.getDetalle_baja());
        } else {
            usuario.setDetalle_baja(null);
        }

        usuario.setEstado(request.getEstado());
        usuarioRepository.save(usuario);
        return new UserResponse(usuario);
    }

    // ─── UserDetailsService (requerido por Spring Security) ──────────────────
    // Spring llama a este método internamente cuando se valida un JWT.
    // El subject del token contiene el nombre de usuario (campo `usuario`).

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreo(usernameOrEmail)
                .or(() -> usuarioRepository.findByUsuario(usernameOrEmail))
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado con: " + usernameOrEmail));

        return new UserDetailsImpl(usuario);
    }
}