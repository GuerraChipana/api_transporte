package com.example.transporte.vehicular.api_transporte.sessions.services;

import com.example.transporte.vehicular.api_transporte.auth.dto.JwtResponse;
import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import com.example.transporte.vehicular.api_transporte.security.jwt.JwtUtils;
import com.example.transporte.vehicular.api_transporte.sessions.dto.UserSessionResponse;
import com.example.transporte.vehicular.api_transporte.sessions.entity.UserSession;
import com.example.transporte.vehicular.api_transporte.sessions.repository.UserSessionRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserSessionService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserSessionRepository sessionRepository;
    private final UsuarioRepository usuarioRepository;

    @Value("${app.jwt.refresh-expiration-ms:2592000000}")
    private long refreshExpirationMs;

    @Transactional
    public JwtResponse register(UserDetailsImpl principal, HttpServletRequest request, JwtUtils jwtUtils) {
        String sessionId = UUID.randomUUID().toString();
        String refreshToken = newRefreshToken();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime refreshExpiry = now.plusNanos(refreshExpirationMs * 1_000_000);

        String ua = request.getHeader("User-Agent");
        UserSession session = new UserSession();
        session.setSessionId(sessionId);
        session.setUsuario(usuarioRepository.getReferenceById(principal.getId()));
        session.setUserAgent(limit(ua, 500));
        session.setDeviceType(deviceType(ua));
        session.setDeviceName(deviceName(ua));
        session.setBrowser(browser(ua));
        session.setOperatingSystem(os(ua));
        session.setIpAddress(limit(request.getRemoteAddr(), 45));
        session.setCreatedAt(now);
        session.setLastSeenAt(now);
        session.setExpiresAt(refreshExpiry);
        session.setRefreshExpiresAt(refreshExpiry);
        session.setRefreshTokenHash(hash(refreshToken));
        sessionRepository.save(session);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
            principal, null, principal.getAuthorities());
        String accessToken = jwtUtils.generateJwtToken(authentication, sessionId);
        return new JwtResponse(accessToken, refreshToken);
    }

    @Transactional(readOnly = true)
    public boolean isActive(String sessionId) {
        return sessionId != null && sessionRepository
            .existsBySessionIdAndRevokedAtIsNullAndExpiresAtAfter(sessionId, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<UserSessionResponse> list(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        return sessionRepository.findActiveByUserId(userId).stream()
            .filter(s -> s.getExpiresAt().isAfter(now))
            .map(UserSessionResponse::from).toList();
    }

    @Transactional
    public void revoke(Long userId, String sessionId) {
        UserSession session = sessionRepository.findById(sessionId)
            .filter(s -> s.getUsuario().getId_user().equals(userId))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        revokeSession(session);
    }

    @Transactional
    public void revokeOthers(Long userId, String currentSessionId) {
        sessionRepository.findActiveByUserId(userId).stream()
            .filter(s -> !s.getSessionId().equals(currentSessionId))
            .forEach(this::revokeSession);
    }

    @Transactional
    public JwtResponse rotateRefreshToken(String rawRefreshToken, JwtUtils jwtUtils) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        UserSession session = sessionRepository
            .findByRefreshTokenHashAndRevokedAtIsNullAndRefreshExpiresAtAfter(
                hash(rawRefreshToken), LocalDateTime.now())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        UsuarioActivo.requireEnabled(session.getUsuario().getEstado());

        String newRefreshToken = newRefreshToken();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime refreshExpiry = now.plusNanos(refreshExpirationMs * 1_000_000);

        session.setRefreshTokenHash(hash(newRefreshToken));
        session.setRefreshExpiresAt(refreshExpiry);
        session.setExpiresAt(refreshExpiry);
        session.setLastSeenAt(now);
        sessionRepository.save(session);

        UserDetailsImpl principal = new UserDetailsImpl(session.getUsuario());
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            principal, null, principal.getAuthorities());
        String accessToken = jwtUtils.generateJwtToken(authentication, session.getSessionId());
        return new JwtResponse(accessToken, newRefreshToken);
    }

    private void revokeSession(UserSession session) {
        if (session.getRevokedAt() == null) {
            session.setRevokedAt(LocalDateTime.now());
            session.setRefreshTokenHash(null);
            session.setRefreshExpiresAt(null);
            sessionRepository.save(session);
        }
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[64];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo procesar el token de renovación", e);
        }
    }

    private String deviceType(String ua) {
        String v = ua == null ? "" : ua.toLowerCase(Locale.ROOT);
        if (v.contains("ipad") || v.contains("tablet")) return "TABLET";
        if (v.contains("mobile") || v.contains("android") || v.contains("iphone")) return "MOBILE";
        return "DESKTOP";
    }
    private String deviceName(String ua) {
        return switch (deviceType(ua)) {
            case "MOBILE" -> "Dispositivo móvil";
            case "TABLET" -> "Tablet";
            default -> "Computadora";
        };
    }
    private String browser(String ua) {
        String v = ua == null ? "" : ua;
        if (v.contains("Edg/")) return "Microsoft Edge";
        if (v.contains("Chrome/")) return "Google Chrome";
        if (v.contains("Firefox/")) return "Mozilla Firefox";
        if (v.contains("Safari/")) return "Safari";
        return "Navegador desconocido";
    }
    private String os(String ua) {
        String v = ua == null ? "" : ua.toLowerCase(Locale.ROOT);
        if (v.contains("windows")) return "Windows";
        if (v.contains("mac os") || v.contains("macintosh")) return "macOS";
        if (v.contains("android")) return "Android";
        if (v.contains("iphone") || v.contains("ipad") || v.contains("ios")) return "iOS";
        if (v.contains("linux")) return "Linux";
        return "Sistema desconocido";
    }
    private String limit(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }

    private static class UsuarioActivo {
        static void requireEnabled(Integer estado) {
            if (estado == null || estado != 1) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            }
        }
    }
}