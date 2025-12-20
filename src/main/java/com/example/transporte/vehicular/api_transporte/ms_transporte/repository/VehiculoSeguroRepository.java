package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculoSeguroRepository extends JpaRepository<VehiculoSeguro, Integer> {

    // Buscar el seguro activo de un vehículo
    // (Útil para validar si tiene SOAT vigente)
    Optional<VehiculoSeguro> findByVehiculo_IdVehiAndEstado(Long idVehiculo, Integer estado);

    // Buscar por número de póliza
    Optional<VehiculoSeguro> findBynPoliza(String nPoliza);

    // Listar seguros por aseguradora
    List<VehiculoSeguro> findByAseguradora_IdAseg(Long idAseg);
}