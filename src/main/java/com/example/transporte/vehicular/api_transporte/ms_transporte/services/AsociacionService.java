package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones.DtoAsociacion;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones.DtoAsociacionResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Asociacion;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.AsociacionRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AsociacionService {

    private final AsociacionRepository asociRepo;

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoAsociacionResponse crearAsoci(DtoAsociacion dto) {
        if (asociRepo.existsByNombre(dto.getNombre())) {
            throw new NegocioException("Ya existe esta asocicacion");
        } else if (asociRepo.existsByDocumento(dto.getDocumento())) {
            throw new NegocioException("Ya existe el documento");
        }

        Asociacion asociacion = new Asociacion();
        asociacion.setNombre(dto.getNombre());
        asociacion.setDocumento(dto.getDocumento());
        Asociacion saveAsoci = asociRepo.save(asociacion);

        return DtoAsociacionResponse.fromEntity(saveAsoci);
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoAsociacionResponse actualizarAsoci(Long id, DtoAsociacion dto) {
        Asociacion asociacion = asociRepo.findById(id)
                .orElseThrow(() -> new NegocioException("No se encontro la asociacion"));
        asociacion.setNombre(dto.getNombre());
        asociacion.setDocumento(dto.getDocumento());
        Asociacion asociacion2 = asociRepo.save(asociacion);
        return DtoAsociacionResponse.fromEntity(asociacion2);
    }

    @Transactional(readOnly = true)
    public List<DtoAsociacionResponse> listar() {
        return asociRepo.findAll()
                .stream()
                .map(DtoAsociacionResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public DtoAsociacionResponse obtenerPorId(Long id) {
        return asociRepo.findById(id)
                .map(DtoAsociacionResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Asociacion no encontrada"));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoAsociacionResponse cambiarEstado(Long id, DTOCambioEstado dto) {
        Asociacion asociacion = asociRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Asociacion no encontrada"));

        if (asociacion.getEstado() == 1 && dto.getEstado() == 0 &&
                (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank())) {

            throw new IllegalArgumentException(
                    "El detalle de baja es obligatorio al desactivar el vehículo");
        }
        asociacion.setEstado(dto.getEstado());
        asociacion.setDetalle_baja(dto.getEstado() == 0 ? dto.getDetalle_baja() : null);
        return DtoAsociacionResponse.fromEntity(asociRepo.save(asociacion));

    }
}
