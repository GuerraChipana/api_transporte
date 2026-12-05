package com.example.transporte.vehicular.api_transporte.auth.dto;

import lombok.Data;

@Data
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String refreshToken;
    private boolean requiere2fa = false;
    private String loginToken;

    public JwtResponse() {
    }

    public JwtResponse(String token, String refreshToken) {
        this.token = token;
        this.refreshToken = refreshToken;
    }

    public static JwtResponse requiere2FA(String loginToken) {
        JwtResponse response = new JwtResponse();
        response.requiere2fa = true;
        response.loginToken = loginToken;
        return response;
    }
}