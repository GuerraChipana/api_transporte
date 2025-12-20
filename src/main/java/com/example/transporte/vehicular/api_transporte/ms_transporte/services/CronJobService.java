package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.EstadoVigencia;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.TucRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CronJobService {

    private final TucRepository tucRepository;

    // CRON EXPRESSION: "segundo minuto hora dia mes dia_semana"
    // "0 0 0 * * *" = Todos los días a la medianoche en punto (00:00:00)
    // "0 1 0 * * *" = Todos los días a las 00:01:00 AM (Por seguridad)
    @Scheduled(cron = "0 1 0 * * *") 
    public void barridoDiarioDeVencimientos() {
        System.out.println(">>> [CRON JOB] Iniciando verificación de TUCs vencidos...");

        // Ejecutamos la actualización masiva
        int cantidadActualizada = tucRepository.actualizarTucsVencidos(
                LocalDate.now(),           // Fecha de hoy
                EstadoVigencia.VENCIDO,    // A qué estado pasar
                EstadoVigencia.NO_VENCIDO  // Qué estado buscar
        );

        if (cantidadActualizada > 0) {
            System.out.println(">>> [CRON JOB] Se actualizaron " + cantidadActualizada + " TUCs a estado VENCIDO.");
        } else {
            System.out.println(">>> [CRON JOB] Todo en orden. No hubo nuevos vencimientos hoy.");
        }
    }
}