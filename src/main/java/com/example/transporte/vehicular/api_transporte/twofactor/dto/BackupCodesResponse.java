package com.example.transporte.vehicular.api_transporte.twofactor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class BackupCodesResponse {
    private List<String> codigos;
}