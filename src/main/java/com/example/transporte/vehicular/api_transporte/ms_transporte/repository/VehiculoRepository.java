package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    // Buscar por placa (Para el login del vehículo o búsquedas)
    Optional<Vehiculo> findByPlaca(String placa);

    // Verificar si existe la placa (Para validaciones antes de crear/editar)
    boolean existsByPlaca(String placa);

    // Validar duplicados de tarjeta de propiedad
    boolean existsBynTarjeta(String nTarjeta);

    // Validar duplicados de motor
    boolean existsBynMotor(String nMotor);

    Optional<Vehiculo> findByPlacaAndEstado(String placa, Integer estado);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);
}