package com.example.transporte.vehicular.api_transporte.auth.password;

import com.example.transporte.vehicular.api_transporte.auth.services.CorreoService;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.util.RateLimitService;
import com.example.transporte.vehicular.api_transporte.sessions.services.UserSessionService;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final int MINUTOS_VIGENCIA = 10;
    private static final int MAX_INTENTOS = 5;
    private static final String ERROR_CODIGO = "El código no es válido o ya venció";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetCodeRepository codeRepository;
    private final PasswordEncoder passwordEncoder;
    private final RateLimitService rateLimitService;
    private final UserSessionService sessionService;
    private final CorreoService correoService;

    // Nunca revela si el correo existe: si no está en user_sistemas, no hace nada.
    @Transactional
    public void solicitarCodigo(String correo) {
        rateLimitService.validarIntento("reset-solicitar:" + correo.toLowerCase(Locale.ROOT));

        usuarioRepository.findByCorreo(correo)
                .filter(this::estaActivo)
                .ifPresent(usuario -> {
                    String codigo = String.format("%06d", RANDOM.nextInt(1_000_000));
                    codeRepository.eliminarPorUsuario(usuario.getId_user());

                    PasswordResetCode registro = new PasswordResetCode();
                    registro.setUsuario(usuario);
                    registro.setCodigoHash(passwordEncoder.encode(codigo));
                    registro.setExpiraEn(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
                    codeRepository.save(registro);

                    correoService.enviarCodigo(usuario.getCorreo(), codigo);
                });
    }

    // noRollbackFor: el contador de intentos fallidos debe quedar guardado.
    @Transactional(noRollbackFor = NegocioException.class)
    public void restablecer(RestablecerPasswordRequest request) {
        rateLimitService.validarIntento("reset-validar:" + request.getCorreo().toLowerCase(Locale.ROOT));

        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo())
                .filter(this::estaActivo)
                .orElseThrow(() -> new NegocioException(ERROR_CODIGO));

        PasswordResetCode registro = codeRepository.buscarPorUsuario(usuario.getId_user())
                .filter(c -> c.getExpiraEn().isAfter(LocalDateTime.now()))
                .filter(c -> c.getIntentos() < MAX_INTENTOS)
                .orElseThrow(() -> new NegocioException(ERROR_CODIGO));

        if (!passwordEncoder.matches(request.getCodigo(), registro.getCodigoHash())) {
            registro.setIntentos(registro.getIntentos() + 1);
            codeRepository.save(registro);
            throw new NegocioException(ERROR_CODIGO);
        }

        usuario.setContrasena(passwordEncoder.encode(request.getPasswordNueva()));
        usuarioRepository.save(usuario);
        codeRepository.eliminarPorUsuario(usuario.getId_user());
        // Sin sesión actual que conservar: cierra todas. El 2FA no se toca.
        sessionService.revokeOthers(usuario.getId_user(), null);
    }

    private boolean estaActivo(Usuario usuario) {
        return usuario.getEstado() != null && usuario.getEstado() == 1;
    }
}