package com.example.transporte.vehicular.api_transporte.twofactor.repository;

import com.example.transporte.vehicular.api_transporte.twofactor.entity.TwoFactorBackupCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface TwoFactorBackupCodeRepository extends JpaRepository<TwoFactorBackupCode, Long> {

    @Query("SELECT c FROM TwoFactorBackupCode c WHERE c.codigoHash = :codigoHash AND c.usuario.id_user = :idUsuario AND c.usadoEn IS NULL")
    Optional<TwoFactorBackupCode> buscarCodigoVigente(@Param("codigoHash") String codigoHash,
            @Param("idUsuario") Long idUsuario);

    @Query("SELECT COUNT(c) FROM TwoFactorBackupCode c WHERE c.usuario.id_user = :idUsuario AND c.usadoEn IS NULL")
    long contarVigentesPorUsuario(@Param("idUsuario") Long idUsuario);

    @Modifying
    @Query("DELETE FROM TwoFactorBackupCode c WHERE c.usuario.id_user = :idUsuario")
    void eliminarPorUsuario(@Param("idUsuario") Long idUsuario);
}