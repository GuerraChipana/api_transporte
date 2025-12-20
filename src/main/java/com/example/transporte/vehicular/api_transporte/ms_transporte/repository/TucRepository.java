package com.example.transporte.vehicular.api_transporte.ms_transporte.repository;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.EstadoVigencia;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Repository
public interface TucRepository extends JpaRepository<Tuc, Integer> {

    // @Modifying: Indica que esta query va a CAMBIAR datos, no solo leerlos.
    // @Transactional: Asegura que si falla a la mitad, no haga cambios parciales.
    @Modifying
    @Transactional
    @Query("UPDATE Tuc t SET t.estado_vigencia = :vencido WHERE t.fecha_hasta < :hoy AND t.estado_vigencia = :noVencido")
    int actualizarTucsVencidos(LocalDate hoy, EstadoVigencia vencido, EstadoVigencia noVencido);
}