package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PersonaDto {
    
    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "\\d{8}", message = "El DNI debe tener exactamente 8 dígitos numéricos")
    private String dni;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder los 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(max = 100, message = "El apellido paterno no puede exceder los 100 caracteres")
    private String apPaterno;

    @NotBlank(message = "El apellido materno es obligatorio")
    @Size(max = 100, message = "El apellido materno no puede exceder los 100 caracteres")
    private String apMaterno;

    @Pattern(regexp = "9\\d{8}", message = "El teléfono debe iniciar con 9 y tener 9 dígitos")
    private String telefono;

    @Size(max = 6, message = "El ubigeo debe tener máximo 6 caracteres")
    private String ubigeo;

    @Email(message = "El correo debe tener un formato válido")
    @Size(max = 150, message = "El correo no puede exceder los 150 caracteres")
    private String correo;

    @Size(max = 255, message = "El domicilio no puede exceder los 255 caracteres")
    private String domicilio;
    
    // Este campo recibe el string gigante en Base64 desde el Frontend
    private String fotoBase64; 
}