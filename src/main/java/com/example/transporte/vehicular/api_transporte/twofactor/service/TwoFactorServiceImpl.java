package com.example.transporte.vehicular.api_transporte.twofactor.service;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.config.util.RateLimitService;
import com.example.transporte.vehicular.api_transporte.config.util.TotpEncryptionUtil;
import com.example.transporte.vehicular.api_transporte.twofactor.dto.Setup2FAResponse;
import com.example.transporte.vehicular.api_transporte.twofactor.dto.TwoFactorStatusResponse;
import com.example.transporte.vehicular.api_transporte.twofactor.entity.TwoFactorBackupCode;
import com.example.transporte.vehicular.api_transporte.twofactor.repository.TwoFactorBackupCodeRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.secret.SecretGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TwoFactorServiceImpl implements TwoFactorService {

    private static final String ISSUER = "Municipalidad TAI - Transporte";
    private static final int CANTIDAD_CODIGOS_RESPALDO = 10;
    private static final String ALFABETO_RESPALDO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // sin 0/O/1/I

    private final UsuarioRepository usuarioRepository;
    private final TwoFactorBackupCodeRepository backupCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final TotpEncryptionUtil totpEncryptionUtil;
    private final RateLimitService rateLimitService;
    private final SecretGenerator secretGenerator;
    private final CodeVerifier codeVerifier;

    @Override
    @Transactional
    public Setup2FAResponse iniciarConfiguracion(Long idUsuario) {
        Usuario usuario = obtenerUsuario(idUsuario);
        if (Boolean.TRUE.equals(usuario.getIs_two_factor_enabled())) {
            throw new NegocioException("El doble factor ya está activado. Desactívalo antes de reconfigurarlo.");
        }

        String secretoBase32 = secretGenerator.generate();
        usuario.setTwo_factor_secret(totpEncryptionUtil.encrypt(secretoBase32));
        usuarioRepository.save(usuario);

        QrData data = new QrData.Builder()
                .label(usuario.getCorreo())
                .secret(secretoBase32)
                .issuer(ISSUER)
                .algorithm(HashingAlgorithm.SHA1)
                .digits(6)
                .period(30)
                .build();

        return new Setup2FAResponse(secretoBase32, data.getUri());
    }

    @Override
    @Transactional
    public List<String> activar(Long idUsuario, String codigo) {
        Usuario usuario = obtenerUsuario(idUsuario);
        if (Boolean.TRUE.equals(usuario.getIs_two_factor_enabled())) {
            throw new NegocioException("El doble factor de autenticación ya está activado");
        }
        if (usuario.getTwo_factor_secret() == null) {
            throw new NegocioException("Primero debes generar el código QR antes de activar el 2FA");
        }

        String claveIntentos = "2fa-activar:" + idUsuario;
        rateLimitService.validarIntento(claveIntentos);

        String secreto = totpEncryptionUtil.decrypt(usuario.getTwo_factor_secret());
        if (!codeVerifier.isValidCode(secreto, codigo)) {
            throw new NegocioException("El código ingresado no es válido");
        }
        rateLimitService.limpiar(claveIntentos);

        usuario.setIs_two_factor_enabled(true);
        usuarioRepository.save(usuario);

        backupCodeRepository.eliminarPorUsuario(idUsuario);
        return generarCodigosRespaldo(usuario);
    }

    @Override
    @Transactional
    public void desactivar(Long idUsuario, String password, String codigo) {
        Usuario usuario = obtenerUsuario(idUsuario);
        if (!Boolean.TRUE.equals(usuario.getIs_two_factor_enabled())) {
            throw new NegocioException("El doble factor de autenticación no está activado");
        }

        boolean tienePassword = password != null && !password.isBlank();
        boolean tieneCodigo = codigo != null && !codigo.isBlank();
        if (!tienePassword && !tieneCodigo) {
            throw new NegocioException("Debes confirmar con tu contraseña o con un código de verificación");
        }

        String claveIntentos = "2fa-desactivar:" + idUsuario;
        rateLimitService.validarIntento(claveIntentos);

        boolean confirmado = false;
        if (tienePassword && usuario.getContrasena() != null
                && passwordEncoder.matches(password, usuario.getContrasena())) {
            confirmado = true;
        } else if (tieneCodigo) {
            String secreto = totpEncryptionUtil.decrypt(usuario.getTwo_factor_secret());
            confirmado = codeVerifier.isValidCode(secreto, codigo);
        }

        if (!confirmado) {
            throw new NegocioException(
                    "No se pudo confirmar tu identidad. Verifica tu contraseña o código.", HttpStatus.UNAUTHORIZED);
        }
        rateLimitService.limpiar(claveIntentos);

        usuario.setIs_two_factor_enabled(false);
        usuario.setTwo_factor_secret(null);
        usuarioRepository.save(usuario);
        backupCodeRepository.eliminarPorUsuario(idUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public TwoFactorStatusResponse obtenerEstado(Long idUsuario) {
        Usuario usuario = obtenerUsuario(idUsuario);
        boolean activo = Boolean.TRUE.equals(usuario.getIs_two_factor_enabled());
        long restantes = activo ? backupCodeRepository.contarVigentesPorUsuario(idUsuario) : 0;
        return new TwoFactorStatusResponse(activo, restantes);
    }

    @Override
    @Transactional
    public List<String> regenerarCodigosRespaldo(Long idUsuario, String codigo) {
        Usuario usuario = obtenerUsuario(idUsuario);
        if (!Boolean.TRUE.equals(usuario.getIs_two_factor_enabled())) {
            throw new NegocioException("El doble factor no está activado");
        }

        String claveIntentos = "2fa-regenerar:" + idUsuario;
        rateLimitService.validarIntento(claveIntentos);

        String secreto = totpEncryptionUtil.decrypt(usuario.getTwo_factor_secret());
        if (!codeVerifier.isValidCode(secreto, codigo)) {
            throw new NegocioException("El código ingresado no es válido");
        }
        rateLimitService.limpiar(claveIntentos);

        backupCodeRepository.eliminarPorUsuario(idUsuario);
        return generarCodigosRespaldo(usuario);
    }

    @Override
    @Transactional
    public void validarCodigoLogin(Usuario usuario, String codigo) {
        String claveIntentos = "2fa-login:" + usuario.getId_user();
        rateLimitService.validarIntento(claveIntentos);

        if (usuario.getTwo_factor_secret() != null) {
            String secreto = totpEncryptionUtil.decrypt(usuario.getTwo_factor_secret());
            if (codeVerifier.isValidCode(secreto, codigo)) {
                rateLimitService.limpiar(claveIntentos);
                return;
            }
        }

        String codigoNormalizado = codigo == null ? "" : codigo.trim().toUpperCase().replace(" ", "");
        Optional<TwoFactorBackupCode> backup = backupCodeRepository
                .buscarCodigoVigente(hash(codigoNormalizado), usuario.getId_user());

        if (backup.isPresent()) {
            TwoFactorBackupCode bc = backup.get();
            bc.setUsadoEn(java.time.LocalDateTime.now());
            backupCodeRepository.save(bc);
            rateLimitService.limpiar(claveIntentos);
            return;
        }

        throw new NegocioException("El código de verificación no es válido", HttpStatus.UNAUTHORIZED);
    }

    private List<String> generarCodigosRespaldo(Usuario usuario) {
        SecureRandom random = new SecureRandom();
        List<String> planos = new ArrayList<>();
        List<TwoFactorBackupCode> entidades = new ArrayList<>();

        for (int i = 0; i < CANTIDAD_CODIGOS_RESPALDO; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < 10; j++) {
                sb.append(ALFABETO_RESPALDO.charAt(random.nextInt(ALFABETO_RESPALDO.length())));
            }
            sb.insert(5, '-'); // formato XXXXX-XXXXX, más legible
            String plano = sb.toString();
            planos.add(plano);

            TwoFactorBackupCode entidad = new TwoFactorBackupCode();
            entidad.setUsuario(usuario);
            entidad.setCodigoHash(hash(plano));
            entidades.add(entidad);
        }

        backupCodeRepository.saveAll(entidades);
        return planos;
    }

    private String hash(String valor) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo procesar el código", e);
        }
    }

    private Usuario obtenerUsuario(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con ID: " + idUsuario));
    }
}