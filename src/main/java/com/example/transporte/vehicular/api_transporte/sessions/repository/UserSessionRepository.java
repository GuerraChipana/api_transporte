package com.example.transporte.vehicular.api_transporte.sessions.repository;

import com.example.transporte.vehicular.api_transporte.sessions.entity.UserSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, String> {
    @Query("select s from UserSession s where s.usuario.id_user = :userId and s.revokedAt is null order by s.lastSeenAt desc")
    List<UserSession> findActiveByUserId(@Param("userId") Long userId);

    boolean existsBySessionIdAndRevokedAtIsNullAndExpiresAtAfter(String sessionId, LocalDateTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserSession> findByRefreshTokenHashAndRevokedAtIsNullAndRefreshExpiresAtAfter(
        String refreshTokenHash, LocalDateTime now);
}