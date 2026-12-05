package com.example.transporte.vehicular.api_transporte.twofactor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Setup2FAResponse {
    private String secret;
    private String otpauthUrl;
}