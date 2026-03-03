package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.EstadoVigencia;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.Optional;

@Repository
public interface TucRepository extends JpaRepository<Tuc, Long> {

    // @Modifying: Indica que esta query va a CAMBIAR datos, no solo leerlos.
    // @Transactional: Asegura que si falla a la mitad, no haga cambios parciales.
    @Modifying
    @Transactional
    @Query("UPDATE Tuc t SET t.estado_vigencia = :vencido WHERE t.fecha_hasta < :hoy AND t.estado_vigencia = :noVencido")
    int actualizarTucsVencidos(LocalDate hoy, EstadoVigencia vencido, EstadoVigencia noVencido);

    // --- NUEVO MÉTODO PARA TU VALIDACIÓN ---
    boolean existsByNumTucAndAnoTuc(Long numTuc, Year anoTuc);

    // Opcional: Validar si este Empadronamiento ya tiene un TUC vigente este año
    // boolean existsByEmpadronamiento_IdEmpaAndAnoTucAndEstado(Long idEmpa, Year
    // anoTuc, Integer estado);

    // Retorna true si encuentra al menos un TUC asociado a ese ID de
    // Empadronamiento y con ese estado
    boolean existsByEmpadronamiento_IdEmpaAndEstado(Long idEmpa, Integer estado);

    // Si tu estado es Integer (1=Activo, 0=Inactivo)
    long countByEstado(Integer estado);

    Optional<Tuc> findByEmpadronamiento_IdEmpaAndEstado(Long idEmpa, Integer estado);
}