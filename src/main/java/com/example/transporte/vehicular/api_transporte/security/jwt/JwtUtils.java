package com.example.transporte.vehicular.api_transporte.security.jwt;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import io.jsonwebtoken.Claims;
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

    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    private Claims claims(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token).getBody();
    }

    public String getUserNameFromJwtToken(String token) { return claims(token).getSubject(); }
    public String getSessionIdFromJwtToken(String token) { return claims(token).getId(); }
    public long getExpirationMs() { return jwtExpirationMs; }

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
