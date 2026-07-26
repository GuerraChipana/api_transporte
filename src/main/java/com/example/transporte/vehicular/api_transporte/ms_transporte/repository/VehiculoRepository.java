package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
<<<<<<< Updated upstream
import org.springframework.stereotype.Repository;

import java.util.List;
=======
>>>>>>> Stashed changes
import java.util.Optional;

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

<<<<<<< Updated upstream
    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);

    // QUERIES OPTIMIZADAS - Cargan solo datos necesarios con JOIN FETCH
    
    @Query("SELECT v FROM Vehiculo v " +
           "JOIN FETCH v.propietario1 p1 " +
           "LEFT JOIN FETCH v.propietario2 p2 " +
           "WHERE v.estado = 1 " +
           "ORDER BY v.idVehi DESC")
    Page<Vehiculo> findAllActivosOptimizado(Pageable pageable);

    @Query("SELECT v FROM Vehiculo v " +
           "JOIN FETCH v.propietario1 p1 " +
           "LEFT JOIN FETCH v.propietario2 p2 " +
           "ORDER BY v.idVehi DESC")
    Page<Vehiculo> findAllOptimizado(Pageable pageable);

    @Query("SELECT v FROM Vehiculo v " +
           "JOIN FETCH v.propietario1 p1 " +
           "LEFT JOIN FETCH v.propietario2 p2 " +
           "WHERE v.idVehi = :id")
    Optional<Vehiculo> findByIdOptimizado(@Param("id") Long id);

    @Query("SELECT v FROM Vehiculo v " +
           "JOIN FETCH v.propietario1 p1 " +
           "LEFT JOIN FETCH v.propietario2 p2 " +
           "WHERE v.placa = :placa")
    Optional<Vehiculo> findByPlacaOptimizado(@Param("placa") String placa);

    @Query("SELECT v FROM Vehiculo v " +
           "JOIN FETCH v.propietario1 p1 " +
           "LEFT JOIN FETCH v.propietario2 p2 " +
           "WHERE v.placa LIKE %:term% OR v.marca LIKE %:term% " +
           "ORDER BY v.idVehi DESC")
    Page<Vehiculo> buscarPorTermino(@Param("term") String term, Pageable pageable);

    @Query("SELECT v FROM Vehiculo v " +
           "JOIN FETCH v.propietario1 p1 " +
           "LEFT JOIN FETCH v.propietario2 p2 " +
           "WHERE v.estado = :estado " +
           "ORDER BY v.idVehi DESC")
    Page<Vehiculo> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);
=======
       // Si tu estado es Integer (1=Activo, 0=Inactivo)
       long countByEstado(Integer estado);

       // QUERIES OPTIMIZADAS - Cargan solo datos necesarios con JOIN FETCH

       @Query("SELECT v FROM Vehiculo v " +
                     "JOIN FETCH v.propietario1 p1 " +
                     "LEFT JOIN FETCH v.propietario2 p2 " +
                     "WHERE v.estado = 1 " +
                     "ORDER BY v.idVehi DESC")
       Page<Vehiculo> findAllActivosOptimizado(Pageable pageable);

       @Query("SELECT v FROM Vehiculo v " +
                     "JOIN FETCH v.propietario1 p1 " +
                     "LEFT JOIN FETCH v.propietario2 p2 " +
                     "ORDER BY v.idVehi DESC")
       Page<Vehiculo> findAllOptimizado(Pageable pageable);

       @Query("SELECT v FROM Vehiculo v " +
                     "JOIN FETCH v.propietario1 p1 " +
                     "LEFT JOIN FETCH v.propietario2 p2 " +
                     "WHERE v.idVehi = :id")
       Optional<Vehiculo> findByIdOptimizado(@Param("id") Long id);

       @Query("SELECT v FROM Vehiculo v " +
                     "JOIN FETCH v.propietario1 p1 " +
                     "LEFT JOIN FETCH v.propietario2 p2 " +
                     "WHERE v.placa = :placa")
       Optional<Vehiculo> findByPlacaOptimizado(@Param("placa") String placa);

       @Query("SELECT v FROM Vehiculo v " +
                     "JOIN FETCH v.propietario1 p1 " +
                     "LEFT JOIN FETCH v.propietario2 p2 " +
                     "WHERE v.placa LIKE %:term% OR v.marca LIKE %:term% " +
                     "ORDER BY v.idVehi DESC")
       Page<Vehiculo> buscarPorTermino(@Param("term") String term, Pageable pageable);

       @Query("SELECT v FROM Vehiculo v " +
                     "JOIN FETCH v.propietario1 p1 " +
                     "LEFT JOIN FETCH v.propietario2 p2 " +
                     "WHERE v.estado = :estado " +
                     "ORDER BY v.idVehi DESC")
       Page<Vehiculo> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);
>>>>>>> Stashed changes
}