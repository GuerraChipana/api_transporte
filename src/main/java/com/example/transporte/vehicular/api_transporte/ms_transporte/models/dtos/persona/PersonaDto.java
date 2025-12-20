package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona;

import lombok.Data;

@Data
public class PersonaDto {
    private String dni;
    private String nombre;
    private String apPaterno;
    private String apMaterno;
    private String telefono;
    private String ubigeo;
    private String correo;
    private String domicilio;
    
    // Este campo recibe el string gigante en Base64 desde el Frontend
    private String fotoBase64; 
}