package com.example.transporte.vehicular.api_transporte.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;

public class UserDetailsImpl implements UserDetails {

    private final Usuario user;

    public UserDetailsImpl(Usuario user) {
        this.user = user;
    }

    public Long getId() {
        return user.getId_user();
    }

    @Override
    public String getUsername() {
        return user.getUsuario();
    }

    public String getNombre() {
        return user.getNombre();
    }

    public String getApPaterno() {
        return user.getAp_paterno();
    }

    public String getApMaterno() {
        return user.getAp_materno();
    }

    @Override
    public String getPassword() {
        return user.getContrasena();
    }

    public String getFotoUrl() {
        return user.getFotoUrl();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String roleName = "ROLE_" + user.getRol().name();
        return List.of(new SimpleGrantedAuthority(roleName));
    }

    @Override
    public boolean isEnabled() {
        return user.getEstado() == 1;
    }

    public String getCorreo() {
        return user.getCorreo();
    }

    public String getRolNombre() {
        return user.getRol().name();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
}
