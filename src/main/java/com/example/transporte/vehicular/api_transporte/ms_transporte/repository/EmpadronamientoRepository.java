package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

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

    // 1. Buscar empadronamiento activo de un vehículo
    Optional<Empadronamiento> findByVehiculo_IdVehiAndEstado(Long idVehiculo, Integer estado);

    // 2. Listar todos los empadronamientos de una asociación
    List<Empadronamiento> findByAsociacion_IdAsoci(Long idAsoci);

    // 3. Validar si existe (devuelve true/false)
    boolean existsBynumEmpadronamientoAndEstado(Long numEmpadronamiento, Integer estado);

    // 3.1. Buscar QUIÉN tiene el número
    Optional<Empadronamiento> findBynumEmpadronamientoAndEstado(Long numEmpadronamiento, Integer estado);

    // 4. Validar si el vehículo ya tiene un empadronamiento activo
    boolean existsByVehiculoAndEstado(Vehiculo vehiculo, Integer estado);

    long countByEstado(Integer estado);

    // --- QUERIES OPTIMIZADAS CON @EntityGraph ---
    // Trae el Empadronamiento, su Vehículo y la Asociación en 1 sola consulta

    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e")
    Page<Empadronamiento> findAllOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e WHERE e.estado = 1")
    Page<Empadronamiento> findAllActivosOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e WHERE e.estado = :estado")
    Page<Empadronamiento> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);

    // Búsqueda por Nro de Padrón, Placa del Vehículo o Nombre de Asociación
    @EntityGraph(attributePaths = {"vehiculo", "asociacion"})
    @Query("SELECT e FROM Empadronamiento e WHERE CAST(e.numEmpadronamiento AS string) LIKE %:term% OR e.vehiculo.placa LIKE %:term% OR e.asociacion.nombre LIKE %:term%")
    Page<Empadronamiento> buscarPorTermino(@Param("term") String term, Pageable pageable);
}