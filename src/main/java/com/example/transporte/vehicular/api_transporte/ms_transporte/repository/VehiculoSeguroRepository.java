package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehiculoSeguroRepository extends JpaRepository<VehiculoSeguro, Long> {

    Optional<VehiculoSeguro> findByVehiculo_IdVehiAndEstado(Long idVehiculo, Integer estado);
    Optional<VehiculoSeguro> findByNumPoliza(String numPoliza);
    List<VehiculoSeguro> findByAseguradora_IdAseg(Long idAseg);
    long countByEstado(Integer estado);

    @Query("SELECT COUNT(s) FROM VehiculoSeguro s WHERE s.estado = :estado AND s.fecha_vigencia_hasta BETWEEN :desde AND :hasta")
    long contarPorVencer(@Param("estado") Integer estado, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("SELECT COUNT(s) FROM VehiculoSeguro s WHERE s.estado = :estado AND s.fecha_vigencia_hasta < :hoy")
    long contarVencidos(@Param("estado") Integer estado, @Param("hoy") LocalDate hoy);

    @Modifying
    @Query("UPDATE VehiculoSeguro s SET s.estado_vencimiento = 'Vencido' " +
            "WHERE s.fecha_vigencia_hasta < :fechaHoy " +
            "AND s.estado_vencimiento = 'No Vencido' AND s.estado = 1")
    int actualizarSegurosVencidos(@Param("fechaHoy") LocalDate fechaHoy);

    @EntityGraph(attributePaths = {"aseguradora", "vehiculo"})
    @Query("SELECT s FROM VehiculoSeguro s")
    Page<VehiculoSeguro> findAllOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"aseguradora", "vehiculo"})
    @Query("SELECT s FROM VehiculoSeguro s WHERE s.estado = 1")
    Page<VehiculoSeguro> findAllActivosOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"aseguradora", "vehiculo"})
    @Query("SELECT s FROM VehiculoSeguro s WHERE s.estado = :estado")
    Page<VehiculoSeguro> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);

    @EntityGraph(attributePaths = {"aseguradora", "vehiculo"})
    @Query("SELECT s FROM VehiculoSeguro s WHERE s.numPoliza LIKE %:term% OR s.vehiculo.placa LIKE %:term% OR s.aseguradora.aseguradora LIKE %:term%")
    Page<VehiculoSeguro> buscarPorTermino(@Param("term") String term, Pageable pageable);
}
