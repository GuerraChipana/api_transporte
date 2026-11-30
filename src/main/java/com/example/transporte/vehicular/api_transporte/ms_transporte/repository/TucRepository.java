package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.EstadoVigencia;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.Optional;

public interface TucRepository extends JpaRepository<Tuc, Long> {

    @Modifying
    @Transactional
    @Query("UPDATE Tuc t SET t.estado_vigencia = :vencido WHERE t.fecha_hasta < :hoy AND t.estado_vigencia = :noVencido")
    int actualizarTucsVencidos(LocalDate hoy, EstadoVigencia vencido, EstadoVigencia noVencido);

    boolean existsByNumTucAndAnoTuc(Long numTuc, Year anoTuc);
    boolean existsByEmpadronamiento_IdEmpaAndEstado(Long idEmpa, Integer estado);
    long countByEstado(Integer estado);

    @Query("SELECT COUNT(t) FROM Tuc t WHERE t.estado = :estado AND t.fecha_hasta BETWEEN :desde AND :hasta")
    long contarPorVencer(@Param("estado") Integer estado, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("SELECT COUNT(t) FROM Tuc t WHERE t.estado = :estado AND t.fecha_hasta < :hoy")
    long contarVencidos(@Param("estado") Integer estado, @Param("hoy") LocalDate hoy);

    Optional<Tuc> findByEmpadronamiento_IdEmpaAndEstado(Long idEmpa, Integer estado);

    @EntityGraph(attributePaths = {"empadronamiento", "empadronamiento.vehiculo"})
    @Query("SELECT t FROM Tuc t")
    Page<Tuc> findAllOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"empadronamiento", "empadronamiento.vehiculo"})
    @Query("SELECT t FROM Tuc t WHERE t.estado = 1")
    Page<Tuc> findAllActivosOptimizado(Pageable pageable);

    @EntityGraph(attributePaths = {"empadronamiento", "empadronamiento.vehiculo"})
    @Query("SELECT t FROM Tuc t WHERE t.estado = :estado")
    Page<Tuc> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);

    @EntityGraph(attributePaths = {"empadronamiento", "empadronamiento.vehiculo"})
    @Query("SELECT t FROM Tuc t WHERE CAST(t.numTuc AS string) LIKE %:term% OR t.empadronamiento.vehiculo.placa LIKE %:term%")
    Page<Tuc> buscarPorTermino(@Param("term") String term, Pageable pageable);
}
