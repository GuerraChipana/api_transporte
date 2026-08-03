package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

       Optional<Vehiculo> findByPlaca(String placa);

       boolean existsByPlaca(String placa);

       boolean existsBynTarjeta(String nTarjeta);

       boolean existsBynMotor(String nMotor);

       Optional<Vehiculo> findByPlacaAndEstado(String placa, Integer estado);

       long countByEstado(Integer estado);

       // --- QUERIES OPTIMIZADAS CON COUNTQUERY ---

       @Query(
           value = "SELECT v FROM Vehiculo v " +
                   "JOIN FETCH v.propietario1 p1 " +
                   "LEFT JOIN FETCH v.propietario2 p2 " +
                   "WHERE v.estado = 1",
           countQuery = "SELECT COUNT(v) FROM Vehiculo v WHERE v.estado = 1"
       )
       Page<Vehiculo> findAllActivosOptimizado(Pageable pageable);

       @Query(
           value = "SELECT v FROM Vehiculo v " +
                   "JOIN FETCH v.propietario1 p1 " +
                   "LEFT JOIN FETCH v.propietario2 p2",
           countQuery = "SELECT COUNT(v) FROM Vehiculo v"
       )
       Page<Vehiculo> findAllOptimizado(Pageable pageable);

       @Query(
           value = "SELECT v FROM Vehiculo v " +
                   "JOIN FETCH v.propietario1 p1 " +
                   "LEFT JOIN FETCH v.propietario2 p2 " +
                   "WHERE v.idVehi = :id"
       )
       Optional<Vehiculo> findByIdOptimizado(@Param("id") Long id);

       @Query(
           value = "SELECT v FROM Vehiculo v " +
                   "JOIN FETCH v.propietario1 p1 " +
                   "LEFT JOIN FETCH v.propietario2 p2 " +
                   "WHERE v.placa = :placa"
       )
       Optional<Vehiculo> findByPlacaOptimizado(@Param("placa") String placa);

       @Query(
           value = "SELECT v FROM Vehiculo v " +
                   "JOIN FETCH v.propietario1 p1 " +
                   "LEFT JOIN FETCH v.propietario2 p2 " +
                   "WHERE v.placa LIKE %:term% OR v.marca LIKE %:term%",
           countQuery = "SELECT COUNT(v) FROM Vehiculo v WHERE v.placa LIKE %:term% OR v.marca LIKE %:term%"
       )
       Page<Vehiculo> buscarPorTermino(@Param("term") String term, Pageable pageable);

       @Query(
           value = "SELECT v FROM Vehiculo v " +
                   "JOIN FETCH v.propietario1 p1 " +
                   "LEFT JOIN FETCH v.propietario2 p2 " +
                   "WHERE v.estado = :estado",
           countQuery = "SELECT COUNT(v) FROM Vehiculo v WHERE v.estado = :estado"
       )
       Page<Vehiculo> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);
}