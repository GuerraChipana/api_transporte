package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PersonaResponseDto {
    
    private Long idPers;
    private String dni;
    private String nombre;
    
    // Le decimos a Jackson que al convertirlo a JSON, use snake_case
    @JsonProperty("ap_paterno")
    private String apPaterno;
    
    @JsonProperty("ap_materno")
    private String apMaterno;
    
    private String telefono;
    private String ubigeo;
    private String correo;
    private String domicilio;
    private String foto;
    private Integer estado;
    
    @JsonProperty("detalle_baja")
    private String detalleBaja;

    // Método estático para mapear fácilmente de Entidad a DTO
    public static PersonaResponseDto fromEntity(Persona p) {
        return PersonaResponseDto.builder()
                .idPers(p.getIdPers())
                .dni(p.getDni())
                .nombre(p.getNombre())
                .apPaterno(p.getAp_paterno()) // Suponiendo que tu entidad usa snake_case
                .apMaterno(p.getAp_materno())
                .telefono(p.getTelefono())
                .ubigeo(p.getUbigeo())
                .correo(p.getCorreo())
                .domicilio(p.getDomicilio())
                .foto(p.getFoto())
                .estado(p.getEstado())
                .detalleBaja(p.getDetalle_baja())
                .build();
    }
}