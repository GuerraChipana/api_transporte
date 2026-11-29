package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes.DistribucionAsociacionDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmpadronamientoRepository extends JpaRepository<Empadronamiento, Long> {

    Optional<Empadronamiento> findByVehiculo_IdVehiAndEstado(Long idVehiculo, Integer estado);
    List<Empadronamiento> findByAsociacion_IdAsoci(Long idAsoci);
    boolean existsBynumEmpadronamientoAndEstado(Long numEmpadronamiento, Integer estado);
    Optional<Empadronamiento> findBynumEmpadronamientoAndEstado(Long numEmpadronamiento, Integer estado);
    boolean existsByVehiculoAndEstado(Vehiculo vehiculo, Integer estado);
    long countByEstado(Integer estado);

    @Query("SELECT new com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes.DistribucionAsociacionDto(e.asociacion.nombre, COUNT(e.idEmpa)) " +
           "FROM Empadronamiento e WHERE e.estado = 1 AND e.asociacion IS NOT NULL " +
           "GROUP BY e.asociacion.idAsoci, e.asociacion.nombre ORDER BY COUNT(e.idEmpa) DESC")
    List<DistribucionAsociacionDto> obtenerDistribucionPorAsociacion();

    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e")
    Page<Empadronamiento> findAllOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e WHERE e.estado = 1")
    Page<Empadronamiento> findAllActivosOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e WHERE e.estado = :estado")
    Page<Empadronamiento> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);

    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e WHERE CAST(e.numEmpadronamiento AS string) LIKE %:term% OR e.vehiculo.placa LIKE %:term% OR e.asociacion.nombre LIKE %:term%")
    Page<Empadronamiento> buscarPorTermino(@Param("term") String term, Pageable pageable);
}