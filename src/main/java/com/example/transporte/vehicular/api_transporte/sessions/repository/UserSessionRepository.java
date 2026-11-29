package com.example.transporte.vehicular.api_transporte.sessions.repository;

import com.example.transporte.vehicular.api_transporte.sessions.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface UserSessionRepository extends JpaRepository<UserSession, String> {
    List<UserSession> findAllByUsuario_IdUserAndRevokedAtIsNullOrderByLastSeenAtDesc(Long userId);
    boolean existsBySessionIdAndRevokedAtIsNullAndExpiresAtAfter(String sessionId, LocalDateTime now);
}
