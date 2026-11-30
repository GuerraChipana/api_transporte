package com.example.transporte.vehicular.api_transporte.sessions.entity;

import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_sessions", indexes = {
    @Index(name = "idx_user_sessions_user", columnList = "user_id"),
    @Index(name = "idx_user_sessions_expires", columnList = "expires_at"),
    @Index(name = "idx_user_sessions_refresh_hash", columnList = "refresh_token_hash")
})
@Getter @Setter @NoArgsConstructor
public class UserSession {
    @Id
    @Column(name = "session_id", length = 36, nullable = false)
    private String sessionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
        foreignKey = @ForeignKey(name = "fk_user_sessions_user"))
    private Usuario usuario;

    @Column(name = "device_name", length = 120)
    private String deviceName;
    @Column(name = "device_type", length = 30)
    private String deviceType;
    @Column(name = "browser", length = 80)
    private String browser;
    @Column(name = "operating_system", length = 80)
    private String operatingSystem;
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "last_seen_at", nullable = false)
    private LocalDateTime lastSeenAt;
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "refresh_token_hash", length = 64, unique = true)
    private String refreshTokenHash;

    @Column(name = "refresh_expires_at")
    private LocalDateTime refreshExpiresAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (lastSeenAt == null) lastSeenAt = createdAt;
    }
}