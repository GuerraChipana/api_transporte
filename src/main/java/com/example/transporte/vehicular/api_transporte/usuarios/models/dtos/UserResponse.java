package com.example.transporte.vehicular.api_transporte.usuarios.models.dtos;

import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.RolUsuario;
// import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {

    private Long id_user;
    private String nombre;
    private String dni;
    private String ap_paterno;
    private String ap_materno;
    private String correo;
    private String usuario;
    private RolUsuario rol;
    private Integer estado;

    // **** ESTE CONSTRUCTOR ES EL IMPORTANTE Y EL QUE TE FALTABA ****
    public UserResponse(Usuario entity) {
        this.id_user = entity.getId_user();
        this.nombre = entity.getNombre();
        this.dni = entity.getDni();
        entity.getNombre();
        this.ap_paterno = entity.getAp_paterno();
        this.ap_materno = entity.getAp_materno();
        this.correo = entity.getCorreo();
        this.usuario = entity.getUsuario();
        this.rol = entity.getRol();
        this.estado = entity.getEstado();
    }
}
