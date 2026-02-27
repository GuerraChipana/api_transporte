package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda.DtoRequestBusquedaEmpa;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda.DtoRequestBusquedaPlaca;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda.DtoResponseBusquedas;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.EmpadronamientoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.TucRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoSeguroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BusquedaService {

    private final VehiculoRepository vehiculoRepo;
    private final EmpadronamientoRepository empaRepo;
    private final TucRepository tucRepo;
    private final VehiculoSeguroRepository seguroRepo;

    // ====================================================================
    // 1. BÚSQUEDA POR PLACA
    // ====================================================================
    public DtoResponseBusquedas buscarPorPlaca(DtoRequestBusquedaPlaca dto) {
        Vehiculo vehiculo = vehiculoRepo.findByPlacaAndEstado(dto.getPlaca(), 1)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un vehículo activo con la placa: " + dto.getPlaca()));

        Empadronamiento empadronamiento = empaRepo.findByVehiculo_IdVehiAndEstado(vehiculo.getIdVehi(), 1).orElse(null);

        if (empadronamiento == null) {
            throw new RecursoNoEncontradoException(
                    "El vehículo existe, pero no está empadronado a ninguna asociación.");
        }

        return recolectarDatosAdicionales(empadronamiento, vehiculo);
    }

    // ====================================================================
    // 2. BÚSQUEDA POR PADRÓN
    // ====================================================================
    public DtoResponseBusquedas buscarPorPadron(DtoRequestBusquedaEmpa dto) {

        Long numPadron = Long.valueOf(dto.getNumEmpadronamiento());

        Empadronamiento empadronamiento = empaRepo.findBynumEmpadronamientoAndEstado(numPadron, 1)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el padrón N°: " + numPadron));

        Vehiculo vehiculo = empadronamiento.getVehiculo();

        return recolectarDatosAdicionales(empadronamiento, vehiculo);
    }

    // ====================================================================
    // RECOLECTOR DE DATOS
    // ====================================================================
    private DtoResponseBusquedas recolectarDatosAdicionales(Empadronamiento empadronamiento, Vehiculo vehiculo) {

        // Buscar TUC (Puede ser nulo)
        Tuc tuc = tucRepo.findByEmpadronamiento_IdEmpaAndEstado(empadronamiento.getIdEmpa(), 1).orElse(null);

        // Buscar SOAT (Puede ser nulo)
        VehiculoSeguro seguro = seguroRepo.findByVehiculo_IdVehiAndEstado(vehiculo.getIdVehi(), 1).orElse(null);

        // Mapear todo al Response
        return DtoResponseBusquedas.fromEntity(empadronamiento, tuc, seguro);
    }
}