package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpadronamientoRepository extends JpaRepository<Empadronamiento, Long> {

    // Buscar el empadronamiento actual de un vehículo (por ID del vehículo)
    Optional<Empadronamiento> findByVehiculo_IdVehiAndEstado(Long idVehi, Integer estado);

    // Listar todos los empadronamientos de una asociación específica
    List<Empadronamiento> findByAsociacion_IdAsoci(Long idAsoci);

    // Verificar si ya existe ese número de empadronamiento para evitar duplicados
    boolean existsBynEmpadronamiento(String nEmpadronamiento);
}