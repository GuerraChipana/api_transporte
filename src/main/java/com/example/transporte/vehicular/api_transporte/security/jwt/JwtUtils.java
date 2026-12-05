package com.example.transporte.vehicular.api_transporte.security.jwt;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {
    @Value("${app.jwt.secret}")
    private String jwtSecret;
    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;
    @Value("${app.jwt.twofactor-expiration-ms:300000}")
    private long twoFactorExpirationMs;

    private static final String CLAIM_STAGE = "stage";
    private static final String STAGE_2FA_PENDING = "2fa_pending";

    public String generateJwtToken(Authentication authentication, String sessionId) {
        UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();
        Date now = new Date();
        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setIssuer("municipalidad-distrital-backend")
                .setSubject(user.getUsername())
                .claim("uid", user.getId())
                .claim("correo", user.getCorreo())
                .claim("rol", user.getRolNombre())
                .claim("nombre", user.getNombre())
                .claim("apellidos", user.getApPaterno() + " " + user.getApMaterno())
                .claim("foto", user.getFotoUrl())
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + jwtExpirationMs))
                .setId(sessionId)
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Token de corta duración emitido tras validar usuario/contraseña cuando el
    // usuario
    // tiene 2FA activado. No lleva sessionId real, así que aunque alguien lo use
    // contra
    // un endpoint protegido, AuthTokenFilter lo rechaza
    // (sessionService.isActive(null) = false).
    public String generatePreAuthToken(Long userId, String correo) {
        Date now = new Date();
        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setIssuer("municipalidad-distrital-backend")
                .setSubject(correo)
                .claim("uid", userId)
                .claim(CLAIM_STAGE, STAGE_2FA_PENDING)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + twoFactorExpirationMs))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims validatePreAuthToken(String token) {
        Claims claims = claims(token); // lanza excepción si está vencido o es inválido
        if (!STAGE_2FA_PENDING.equals(claims.get(CLAIM_STAGE, String.class))) {
            throw new JwtException("El token no corresponde a una verificación de doble factor pendiente");
        }
        return claims;
    }

    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    private Claims claims(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody();
    }

    public String getUserNameFromJwtToken(String token) {
        return claims(token).getSubject();
    }

    public String getSessionIdFromJwtToken(String token) {
        return claims(token).getId();
    }

    public long getExpirationMs() {
        return jwtExpirationMs;
    }

    public String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        return header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
    }

    public boolean validateJwtToken(String token) {
        try {
            claims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}