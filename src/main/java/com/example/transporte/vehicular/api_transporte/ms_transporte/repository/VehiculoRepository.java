package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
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

       // --- QUERIES OPTIMIZADAS CON @EntityGraph ---
       // Esto le dice a Hibernate que haga el JOIN automáticamente sin escribir el SQL a mano

       @EntityGraph(attributePaths = {"propietario1", "propietario2"})
       @Query("SELECT v FROM Vehiculo v WHERE v.estado = 1")
       Page<Vehiculo> findAllActivosOptimizado(Pageable pageable);

       @EntityGraph(attributePaths = {"propietario1", "propietario2"})
       @Query("SELECT v FROM Vehiculo v")
       Page<Vehiculo> findAllOptimizado(Pageable pageable);

       @EntityGraph(attributePaths = {"propietario1", "propietario2"})
       @Query("SELECT v FROM Vehiculo v WHERE v.idVehi = :id")
       Optional<Vehiculo> findByIdOptimizado(@Param("id") Long id);

       @EntityGraph(attributePaths = {"propietario1", "propietario2"})
       @Query("SELECT v FROM Vehiculo v WHERE v.placa = :placa")
       Optional<Vehiculo> findByPlacaOptimizado(@Param("placa") String placa);

       @EntityGraph(attributePaths = {"propietario1", "propietario2"})
       @Query("SELECT v FROM Vehiculo v WHERE v.placa LIKE %:term% OR v.marca LIKE %:term%")
       Page<Vehiculo> buscarPorTermino(@Param("term") String term, Pageable pageable);

       @EntityGraph(attributePaths = {"propietario1", "propietario2"})
       @Query("SELECT v FROM Vehiculo v WHERE v.estado = :estado")
       Page<Vehiculo> findByEstadoOptimizado(@Param("estado") Integer estado, Pageable pageable);
       @Query(value = "SELECT DATE_FORMAT(registros.fecha_creacion, '%Y-%m') AS periodo, COUNT(*) AS cantidad " +
              "FROM (" +
              " SELECT fecha_creacion FROM vehiculos WHERE fecha_creacion >= :desde " +
              " UNION ALL SELECT fecha_creacion FROM personas WHERE fecha_creacion >= :desde " +
              " UNION ALL SELECT fecha_creacion FROM conductores WHERE fecha_creacion >= :desde " +
              " UNION ALL SELECT fecha_creacion FROM asociaciones WHERE fecha_creacion >= :desde " +
              " UNION ALL SELECT fecha_creacion FROM empadronamientos WHERE fecha_creacion >= :desde " +
              " UNION ALL SELECT fecha_creacion FROM tuc WHERE fecha_creacion >= :desde " +
              " UNION ALL SELECT fecha_creacion FROM aseguradoras WHERE fecha_creacion >= :desde " +
              " UNION ALL SELECT fecha_creacion FROM vehiculo_seguros WHERE fecha_creacion >= :desde " +
              ") registros GROUP BY DATE_FORMAT(registros.fecha_creacion, '%Y-%m') ORDER BY periodo", nativeQuery = true)
       java.util.List<Object[]> contarRegistrosPorMes(@Param("desde") java.time.LocalDateTime desde);

}