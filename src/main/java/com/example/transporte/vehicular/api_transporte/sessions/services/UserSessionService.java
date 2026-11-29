package com.example.transporte.vehicular.api_transporte.sessions.services;

import com.example.transporte.vehicular.api_transporte.security.UserDetailsImpl;
import com.example.transporte.vehicular.api_transporte.sessions.dto.UserSessionResponse;
import com.example.transporte.vehicular.api_transporte.sessions.entity.UserSession;
import com.example.transporte.vehicular.api_transporte.sessions.repository.UserSessionRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserSessionService {
    private final UserSessionRepository sessionRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public String register(UserDetailsImpl principal, HttpServletRequest request, long expirationMs) {
        String id = UUID.randomUUID().toString();
        String ua = request.getHeader("User-Agent");
        UserSession s = new UserSession();
        s.setSessionId(id);
        s.setUsuario(usuarioRepository.getReferenceById(principal.getId()));
        s.setUserAgent(limit(ua, 500));
        s.setDeviceType(deviceType(ua));
        s.setDeviceName(deviceName(ua));
        s.setBrowser(browser(ua));
        s.setOperatingSystem(os(ua));
        s.setIpAddress(limit(request.getRemoteAddr(), 45));
        s.setCreatedAt(LocalDateTime.now());
        s.setLastSeenAt(LocalDateTime.now());
        s.setExpiresAt(LocalDateTime.now().plusNanos(expirationMs * 1_000_000));
        sessionRepository.save(s);
        return id;
    }

    @Transactional(readOnly = true)
    public boolean isActive(String sessionId) {
        return sessionId != null && sessionRepository.existsBySessionIdAndRevokedAtIsNullAndExpiresAtAfter(sessionId, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<UserSessionResponse> list(Long userId) {
        return sessionRepository.findAllByUsuario_IdUserAndRevokedAtIsNullOrderByLastSeenAtDesc(userId)
            .stream().filter(s -> s.getExpiresAt().isAfter(LocalDateTime.now()))
            .map(UserSessionResponse::from).toList();
    }

    @Transactional
    public void revoke(Long userId, String sessionId) {
        UserSession s = sessionRepository.findById(sessionId)
            .filter(x -> x.getUsuario().getId_user().equals(userId))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (s.getRevokedAt() == null) {
            s.setRevokedAt(LocalDateTime.now());
            sessionRepository.save(s);
        }
    }

    @Transactional
    public void revokeOthers(Long userId, String currentSessionId) {
        sessionRepository.findAllByUsuario_IdUserAndRevokedAtIsNullOrderByLastSeenAtDesc(userId)
            .stream().filter(s -> !s.getSessionId().equals(currentSessionId))
            .forEach(s -> s.setRevokedAt(LocalDateTime.now()));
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
}
