package com.example.transporte.vehicular.api_transporte.auth.services;

import com.example.transporte.vehicular.api_transporte.auth.dto.JwtResponse;
import com.example.transporte.vehicular.api_transporte.auth.dto.LoginRequest;
import com.example.transporte.vehicular.api_transporte.auth.dto.ValidarLogin2FARequest;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import com.example.transporte.vehicular.api_transporte.security.jwt.JwtUtils;
import com.example.transporte.vehicular.api_transporte.sessions.services.UserSessionService;
import com.example.transporte.vehicular.api_transporte.twofactor.service.TwoFactorService;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UsuarioRepository usuarioRepository;
    private final UserSessionService sessionService;
    private final TwoFactorService twoFactorService;

    @Value("${app.google.client-id}")
    private String googleClientId;

    public JwtResponse loginClasico(LoginRequest request, HttpServletRequest httpRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getCorreo(), request.getContrasena()));
        UserDetailsImpl principal = (UserDetailsImpl) authentication.getPrincipal();

        Usuario usuario = usuarioRepository.findById(principal.getId())
                .orElseThrow(() -> new NegocioException("Usuario no encontrado"));

        if (Boolean.TRUE.equals(usuario.getIs_two_factor_enabled())) {
            String loginToken = jwtUtils.generatePreAuthToken(usuario.getId_user(), usuario.getCorreo());
            return JwtResponse.requiere2FA(loginToken);
        }

        SecurityContextHolder.getContext().setAuthentication(authentication);
        return issueToken(authentication, httpRequest);
    }

    // Segundo paso del login: se llama con el loginToken emitido arriba + el código
    // TOTP/respaldo.
    public JwtResponse validarLogin2FA(ValidarLogin2FARequest request, HttpServletRequest httpRequest) {
        Claims claims;
        try {
            claims = jwtUtils.validatePreAuthToken(request.getLoginToken());
        } catch (Exception e) {
            throw new NegocioException(
                    "El proceso de verificación expiró o es inválido. Inicia sesión nuevamente.",
                    HttpStatus.UNAUTHORIZED);
        }

        Long userId = ((Number) claims.get("uid")).longValue();
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado"));

        if (usuario.getEstado() == null || usuario.getEstado() != 1) {
            throw new NegocioException("Usuario inactivo.", HttpStatus.UNAUTHORIZED);
        }

        twoFactorService.validarCodigoLogin(usuario, request.getCodigo());

        UserDetailsImpl principal = new UserDetailsImpl(usuario);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return issueToken(authentication, httpRequest);
    }

    public JwtResponse loginConGoogle(String googleTokenString, HttpServletRequest httpRequest) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(),
                    new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId)).build();
            GoogleIdToken idToken = verifier.verify(googleTokenString);
            if (idToken == null)
                throw new NegocioException("Token de Google invalido o expirado");
            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            Usuario usuario = usuarioRepository.findByCorreo(email)
                    .orElseThrow(() -> new NegocioException("El correo no esta autorizado."));
            if (usuario.getEstado() == 0)
                throw new NegocioException("Usuario inactivo.");

            if (Boolean.TRUE.equals(usuario.getIs_two_factor_enabled())) {
                String loginToken = jwtUtils.generatePreAuthToken(usuario.getId_user(), usuario.getCorreo());
                return JwtResponse.requiere2FA(loginToken);
            }

            usuario.setProveedorAuth("GOOGLE");
            usuario.setGoogleId(payload.getSubject());
            usuario.setFotoUrl((String) payload.get("picture"));
            usuarioRepository.save(usuario);
            UserDetails details = new UserDetailsImpl(usuario);
            Authentication authentication = new UsernamePasswordAuthenticationToken(details, null,
                    details.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            return issueToken(authentication, httpRequest);
        } catch (NegocioException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error tecnico en autenticacion con Google: {}", e.getMessage(), e);
            throw new NegocioException("Error al procesar la autenticacion con Google. Intente nuevamente.");
        }
    }

    public JwtResponse renovarTokens(String refreshToken) {
        return sessionService.rotateRefreshToken(refreshToken, jwtUtils);
    }

    private JwtResponse issueToken(Authentication authentication, HttpServletRequest request) {
        UserDetailsImpl principal = (UserDetailsImpl) authentication.getPrincipal();
        return sessionService.register(principal, request, jwtUtils);
    }
}