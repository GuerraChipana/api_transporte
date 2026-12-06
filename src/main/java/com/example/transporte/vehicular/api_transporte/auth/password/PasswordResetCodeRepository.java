package com.example.transporte.vehicular.api_transporte.auth.password;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface PasswordResetCodeRepository extends JpaRepository<PasswordResetCode, Long> {

    @Query("SELECT c FROM PasswordResetCode c WHERE c.usuario.id_user = :idUsuario")
    Optional<PasswordResetCode> buscarPorUsuario(@Param("idUsuario") Long idUsuario);

    @Modifying
    @Query("DELETE FROM PasswordResetCode c WHERE c.usuario.id_user = :idUsuario")
    void eliminarPorUsuario(@Param("idUsuario") Long idUsuario);
}
