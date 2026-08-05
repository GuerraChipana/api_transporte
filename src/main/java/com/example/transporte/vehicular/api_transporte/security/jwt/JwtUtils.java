package com.example.transporte.vehicular.api_transporte.security.jwt;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Decoders;

import java.security.Key;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtils {

    @Value("${app.jwt.secret}") // Recuerda poner esto en application.properties
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private int jwtExpirationMs;

    public String generateJwtToken(Authentication authentication) {
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        return Jwts.builder()
                // 1. HEADER ESTÁNDAR
                .setHeaderParam("typ", "JWT")

                // 2. EMISOR (Quién crea el token)
                .setIssuer("municipalidad-distrital-backend")

                // 3. SUJETO (Quién es el dueño)
                .setSubject(userPrincipal.getUsername())

                // 4. CLAIMS PERSONALIZADOS (Tus datos)
                .claim("uid", userPrincipal.getId()) // <--- AGREGA ESTO (El ID de la BD)
                .claim("correo", userPrincipal.getCorreo())
                .claim("rol", userPrincipal.getRolNombre())
                .claim("nombre", userPrincipal.getNombre())
                .claim("apellidos", userPrincipal.getApPaterno() + " " + userPrincipal.getApMaterno())
                .claim("foto", userPrincipal.getFotoUrl())
                // 5. TIEMPOS
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))

                // 6. ID ÚNICO DEL TOKEN (JTI) - Seguridad extra
                .setId(UUID.randomUUID().toString())

                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(authToken);
            return true;
        } catch (Exception e) {
            System.err.println("Token inválido: " + e.getMessage());
        }
        return false;
    }
}