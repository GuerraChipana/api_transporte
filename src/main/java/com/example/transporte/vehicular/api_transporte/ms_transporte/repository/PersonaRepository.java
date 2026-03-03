package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByDni(String dni);

    boolean existsByDni(String dni);

    // Validar duplicados ignorando mayúsculas/minúsculas si quieres
    boolean existsByCorreo(String correo);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);
}