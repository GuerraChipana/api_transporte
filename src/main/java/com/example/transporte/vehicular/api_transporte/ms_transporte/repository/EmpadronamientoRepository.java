package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpadronamientoRepository extends JpaRepository<Empadronamiento, Long> {

    // 1. Buscar empadronamiento activo de un vehículo
    Optional<Empadronamiento> findByVehiculo_IdVehiAndEstado(Long idVehiculo, Integer estado);

    // 2. Listar todos los empadronamientos de una asociación
    List<Empadronamiento> findByAsociacion_IdAsoci(Long idAsoci);

    // 3. Validar si existe (devuelve true/false) - Rápido, pero poca info
    boolean existsBynumEmpadronamientoAndEstado(Long numEmpadronamiento, Integer estado);

    // 3.1. [NUEVO] Buscar QUIÉN tiene el número (devuelve el objeto) - Para el
    // mensaje de error detallado
    Optional<Empadronamiento> findBynumEmpadronamientoAndEstado(Long numEmpadronamiento, Integer estado);

    // 4. Validar si el vehículo ya tiene un empadronamiento activo
    boolean existsByVehiculoAndEstado(Vehiculo vehiculo, Integer estado);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);
}