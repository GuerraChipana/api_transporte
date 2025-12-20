package com.example.transporte.vehicular.api_transporte.usuarios.Repository;

import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Método existente para validaciones
    boolean existsByUsuario(String usuario);

    boolean existsByCorreo(String correo);

    boolean existsByDni(String dni);

    // Método para buscar usuario por su correo (Login)
    Optional<Usuario> findByCorreo(String correo);

    // (Opcional) Puedes dejar este si lo usas en otro lado, pero ya no para login
    Optional<Usuario> findByUsuario(String usuario);
}