package com.example.transporte.vehicular.api_transporte.usuarios.auth.security;

import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Optional;

/**
 * Se ejecuta justo después de que Google autentica al usuario y redirige de vuelta.
 *
 * Flujo completo:
 *   1. El frontend manda al usuario a /oauth2/authorization/google
 *   2. Spring redirige a Google → el usuario acepta
 *   3. Google redirige a /login/oauth2/code/google con un código
 *   4. Spring lo intercambia por el perfil del usuario (OAuth2User)
 *   5. Spring llama a este handler
 *   6. Buscamos al usuario en nuestra BD por correo
 *      - Si existe   → vinculamos el google_id si no lo tiene, generamos JWT
 *      - Si no existe → redirigimos con error (el superadmin debe crearlo primero)
 *   7. Redirigimos al frontend con el JWT en el query param ?token=...
 *      El frontend lo guarda en memoria/localStorage y lo incluye en cada request.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UsuarioRepository usuarioRepository;
    private final JwtUtils jwtUtils;

    // URL base del frontend a la que redirigiremos con el token
    // Ejemplo: http://localhost:5173/oauth2/callback
    @Value("${app.oauth2.redirect-uri}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        // ── Datos que Google nos entrega ──────────────────────────────────────
        String email       = oAuth2User.getAttribute("email");
        String googleId    = oAuth2User.getAttribute("sub");           // ID único de Google
        Boolean emailVerified = oAuth2User.getAttribute("email_verified");

        log.info("OAuth2 login attempt for email: {}", email);

        // ── Buscar usuario en nuestra BD ──────────────────────────────────────
        Optional<Usuario> usuarioOpt = usuarioRepository.findByCorreo(email);

        // ── Caso 1: El correo no está registrado en el sistema ────────────────
        // En un sistema municipal los usuarios los crea el superadmin,
        // no se registran solos. Por eso rechazamos cuentas nuevas de Google.
        if (usuarioOpt.isEmpty()) {
            log.warn("OAuth2 login denied — email not registered: {}", email);
           getRedirectStrategy().sendRedirect(request, response, buildErrorRedirect("NO_ACCOUNT"));
            return;
        }

        Usuario usuario = usuarioOpt.get();

        // ── Caso 2: El usuario está dado de baja ──────────────────────────────
        if (usuario.getEstado() != 1) {
            log.warn("OAuth2 login denied — account disabled: {}", email);
            getRedirectStrategy().sendRedirect(request, response, buildErrorRedirect("ACCOUNT_DISABLED"));
            return;
        }

        // ── Vincular Google a la cuenta existente (primera vez con Google) ─────
        boolean needsSave = false;

        if (usuario.getGoogleId() == null) {
            usuario.setGoogleId(googleId);

            // Si ya tenía login local, el provider pasa a "ambos"
            // Si solo tenía Google desde el principio (raro en este sistema), se queda "google"
            if ("local".equals(usuario.getProvider())) {
                usuario.setProvider("ambos");
            }
            needsSave = true;
            log.info("Google account linked for user: {}", email);
        }

        // Marcar el correo como verificado si Google lo confirma
        if (Boolean.TRUE.equals(emailVerified) && !Boolean.TRUE.equals(usuario.getEmailVerificado())) {
            usuario.setEmailVerificado(true);
            needsSave = true;
        }

        if (needsSave) {
            usuarioRepository.save(usuario);
        }

        // ── Generar JWT igual que en el login normal ───────────────────────────
        // Reutilizamos JwtUtils.generateJwtToken() que ya incluye uid, rol, nombre…
        UserDetailsImpl userDetails = new UserDetailsImpl(usuario);
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

        String jwt = jwtUtils.generateJwtToken(authToken);
        log.info("JWT generated via OAuth2 for user: {}", email);

        // ── Redirigir al frontend con el token ────────────────────────────────
        // El frontend recibe: /oauth2/callback?token=eyJ...
        // y lo procesa igual que si hubiese hecho login normal
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("token", jwt)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    private String buildErrorRedirect(String errorCode) {
        return UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("error", errorCode)
                .build().toUriString();
    }
}