package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Conductor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConductorRepository extends JpaRepository<Conductor, Integer> {

    // Buscar conductor por licencia
    Optional<Conductor> findBynLicencia(String nLicencia);

    // Buscar conductor por el DNI de la persona asociada
    Optional<Conductor> findByPersonaDni(String dni);
}