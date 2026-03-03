package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculoSeguroRepository extends JpaRepository<VehiculoSeguro, Long> {

    // Buscar el seguro activo de un vehículo
    // (Útil para validar si tiene SOAT vigente)
    Optional<VehiculoSeguro> findByVehiculo_IdVehiAndEstado(Long idVehiculo, Integer estado);

    // Buscar por número de póliza
    Optional<VehiculoSeguro> findByNumPoliza(String numPoliza);

    // Listar seguros por aseguradora
    List<VehiculoSeguro> findByAseguradora_IdAseg(Long idAseg);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);

    // --- NUEVO: ACTUALIZACIÓN MASIVA DE SEGUROS VENCIDOS ---
    @Modifying
    @Query("UPDATE VehiculoSeguro s SET s.estado_vencimiento = 'Vencido' " +
            "WHERE s.fecha_vigencia_hasta < :fechaHoy " +
            "AND s.estado_vencimiento = 'No Vencido' " +
            "AND s.estado = 1")
    int actualizarSegurosVencidos(@Param("fechaHoy") LocalDate fechaHoy);

}