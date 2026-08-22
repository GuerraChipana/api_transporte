package com.example.transporte.vehicular.api_transporte.auth.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.example.transporte.vehicular.api_transporte.auth.dto.JwtResponse;
import com.example.transporte.vehicular.api_transporte.auth.dto.LoginRequest;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import com.example.transporte.vehicular.api_transporte.security.jwt.JwtUtils;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UsuarioRepository usuarioRepository;

    @Value("${app.google.client-id}")
    private String googleClientId;

    // 1. LOGIN CLASICO
    public JwtResponse loginClasico(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getCorreo(), request.getContrasena())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        return new JwtResponse(jwt);
    }

    // 2. LOGIN CON GOOGLE
    public JwtResponse loginConGoogle(String googleTokenString) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(googleTokenString);
            if (idToken == null) throw new NegocioException("Token de Google invalido o expirado");

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String googleId = payload.getSubject();
            String pictureUrl = (String) payload.get("picture");

            Usuario usuario = usuarioRepository.findByCorreo(email)
                    .orElseThrow(() -> new NegocioException("El correo " + email + " no esta autorizado."));

            if (usuario.getEstado() == 0) throw new NegocioException("Usuario inactivo.");

            // Actualizar info de Google si cambio
            usuario.setProveedorAuth("GOOGLE");
            usuario.setGoogleId(googleId);
            usuario.setFotoUrl(pictureUrl);
            usuarioRepository.save(usuario);

            // Generar token JWT nativo
            UserDetails userDetails = new UserDetailsImpl(usuario);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String jwt = jwtUtils.generateJwtToken(authentication);
            return new JwtResponse(jwt);

        } catch (NegocioException e) {
            // Re-lanzamos excepciones de negocio sin enmascarar
            throw e;
        } catch (Exception e) {
            // Solo errores tecnicos: logueamos internamente y retornamos mensaje generico
            log.error("Error tecnico en autenticacion con Google: {}", e.getMessage(), e);
            throw new NegocioException("Error al procesar la autenticacion con Google. Intente nuevamente.");
        }
    }
}
