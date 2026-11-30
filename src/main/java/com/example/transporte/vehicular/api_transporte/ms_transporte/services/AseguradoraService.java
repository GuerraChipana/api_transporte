package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora.DtoAseguradaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora.DtoAseguradora;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Aseguradora;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.AseguradoraRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AseguradoraService {

    private final AseguradoraRepository aseguRepo;

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoAseguradaResponse crearAseg(DtoAseguradora dto) {

        if (aseguRepo.existsByAseguradora(dto.getAseguradora())) {
            throw new NegocioException("Ya existe una aseguradora igual" + dto.getAseguradora());
        }

        Aseguradora aseguradora = new Aseguradora();
        aseguradora.setAseguradora(dto.getAseguradora());

        Aseguradora nuevaAseg = aseguRepo.save(aseguradora);

        return DtoAseguradaResponse.fromEntity(nuevaAseg);
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoAseguradaResponse actualizarAseg(Long id, DtoAseguradora dto) {
        Aseguradora aseguradora = aseguRepo.findById(id)
                .orElseThrow(() -> new NegocioException("No se encontró la aseguradora con ID: " + id));
        aseguradora.setAseguradora(dto.getAseguradora());
        Aseguradora actualizadaAseg = aseguRepo.save(aseguradora);
        return DtoAseguradaResponse.fromEntity(actualizadaAseg);
    }

    @Transactional
    public List<DtoAseguradaResponse> listar() {
        return aseguRepo.findAll()
                .stream()
                .map(DtoAseguradaResponse::fromEntity)
                .toList();
    }

    @Transactional 
    public DtoAseguradaResponse obtenerPorId(Long id) {
        return aseguRepo.findById(id)
                .map(DtoAseguradaResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Aseguradora no encontrada"));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoAseguradaResponse cambiarEstado(Long id, DTOCambioEstado dto) {
        Aseguradora aseguradora = aseguRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Aseguradora no encontrada"));

        if (aseguradora.getEstado() == 1 && dto.getEstado() == 0 &&
                (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank())) {

            throw new IllegalArgumentException(
                    "El detalle de baja es obligatorio al desactivar el vehículo");
        }
        aseguradora.setEstado(dto.getEstado());
        aseguradora.setDetalle_baja(dto.getEstado() == 0 ? dto.getDetalle_baja() : null);
        return DtoAseguradaResponse.fromEntity(aseguRepo.save(aseguradora));

    }

}
