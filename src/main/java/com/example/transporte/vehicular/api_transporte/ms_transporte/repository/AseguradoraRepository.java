package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Aseguradora;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AseguradoraRepository extends JpaRepository<Aseguradora, Long> {
    boolean existsByAseguradora(String aseguradora);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);
}