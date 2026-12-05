package com.example.transporte.vehicular.api_transporte.twofactor.service;

import com.example.transporte.vehicular.api_transporte.twofactor.dto.Setup2FAResponse;
import com.example.transporte.vehicular.api_transporte.twofactor.dto.TwoFactorStatusResponse;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import java.util.List;

public interface TwoFactorService {
    Setup2FAResponse iniciarConfiguracion(Long idUsuario);
    List<String> activar(Long idUsuario, String codigo);
    void desactivar(Long idUsuario, String password, String codigo);
    TwoFactorStatusResponse obtenerEstado(Long idUsuario);
    List<String> regenerarCodigosRespaldo(Long idUsuario, String codigo);

    // Usado durante el login (paso 2): valida TOTP o código de respaldo, con rate limit.
    void validarCodigoLogin(Usuario usuario, String codigo);
}