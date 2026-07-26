package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Asociacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsociacionRepository extends JpaRepository<Asociacion, Long> {
    boolean existsByDocumento(String documento);

    boolean existsByNombre(String nombre);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);
}