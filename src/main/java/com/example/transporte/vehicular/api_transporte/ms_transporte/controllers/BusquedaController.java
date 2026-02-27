package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda.DtoRequestBusquedaEmpa;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda.DtoRequestBusquedaPlaca;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda.DtoResponseBusquedas;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.BusquedaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/busquedas")
@RequiredArgsConstructor
public class BusquedaController {

    private final BusquedaService busquedaService;

    // 1. BÚSQUEDA POR PLACA
    // URL: POST /api/busquedas/por-placa
    @PostMapping("/por-placa")
    public ResponseEntity<DtoResponseBusquedas> buscarPorPlaca(@RequestBody DtoRequestBusquedaPlaca dto) {
        return ResponseEntity.ok(busquedaService.buscarPorPlaca(dto));
    }

    // 2. BÚSQUEDA POR PADRÓN (NÚMERO DE EMPADRONAMIENTO)
    // URL: POST /api/busquedas/por-padron
    @PostMapping("/por-padron")
    public ResponseEntity<DtoResponseBusquedas> buscarPorPadron(@RequestBody DtoRequestBusquedaEmpa dto) {
        return ResponseEntity.ok(busquedaService.buscarPorPadron(dto));
    }
}