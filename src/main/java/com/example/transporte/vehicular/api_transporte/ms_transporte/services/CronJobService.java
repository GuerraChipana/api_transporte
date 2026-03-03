package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.EstadoVigencia;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.TucRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoSeguroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CronJobService {

    // Inyectamos AMBOS repositorios
    private final TucRepository tucRepository;
    private final VehiculoSeguroRepository vSeguroRepo; 

    // TAREA 1: TUCs (A la medianoche con 1 minuto)
    @Transactional // Agregamos Transactional por si acaso
    @Scheduled(cron = "16 52 16 * * *") 
    public void barridoDiarioDeVencimientosTuc() {
        System.out.println(">>> [CRON JOB] Verificando TUCs...");

        int cantidad = tucRepository.actualizarTucsVencidos(
                LocalDate.now(),
                EstadoVigencia.VENCIDO,
                EstadoVigencia.NO_VENCIDO
        );

        if (cantidad > 0) {
            System.out.println(">>> [CRON JOB] Se vencieron " + cantidad + " TUCs.");
        }
    }

    // TAREA 2: SEGUROS / SOAT (A la medianoche con 2 minutos)
    // Lo ponemos 1 minuto después ("0 2 0...") para no saturar la BD al mismo tiempo, aunque podrían correr juntos sin problema.
    @Transactional
    @Scheduled(cron = "0 2 0 * * *") 
    public void barridoDiarioDeVencimientosSeguros() {
        System.out.println(">>> [CRON JOB] Verificando Seguros Vehiculares...");

        // Usamos la query optimizada
        int cantidad = vSeguroRepo.actualizarSegurosVencidos(LocalDate.now());

        if (cantidad > 0) {
            System.out.println(">>> [CRON JOB] Se vencieron " + cantidad + " Seguros.");
        }
    }
}