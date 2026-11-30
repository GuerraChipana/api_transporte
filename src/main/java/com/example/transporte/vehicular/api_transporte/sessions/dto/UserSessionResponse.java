package com.example.transporte.vehicular.api_transporte.sessions.dto;

import com.example.transporte.vehicular.api_transporte.sessions.entity.UserSession;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class UserSessionResponse {
    private String sessionId;
    private String deviceName;
    private String deviceType;
    private String browser;
    private String operatingSystem;
    private String ipAddress;
    private LocalDateTime createdAt;
    private LocalDateTime lastSeenAt;
    private LocalDateTime expiresAt;

    public static UserSessionResponse from(UserSession s) {
        return UserSessionResponse.builder()
            .sessionId(s.getSessionId()).deviceName(s.getDeviceName())
            .deviceType(s.getDeviceType()).browser(s.getBrowser())
            .operatingSystem(s.getOperatingSystem()).ipAddress(s.getIpAddress())
            .createdAt(s.getCreatedAt()).lastSeenAt(s.getLastSeenAt())
            .expiresAt(s.getExpiresAt()).build();
    }
}
