package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.config.util.PaginacionUtil;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.EmpadronamientoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.TucRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

@Service
@RequiredArgsConstructor
public class TucService {

    private final TucRepository tucRepo;
    private final EmpadronamientoRepository empaRepo;

    // --- MÉTODOS PAGINADOS NUEVOS ---

    @Transactional
    public PaginaResponse<DtoTucResponse> listarPaginado(int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoTucResponse> page = tucRepo.findAllOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idTuc"))).map(DtoTucResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoTucResponse> listarActivosPaginado(int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoTucResponse> page = tucRepo.findAllActivosOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idTuc"))).map(DtoTucResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoTucResponse> buscarPaginado(String termino, int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoTucResponse> page = tucRepo.buscarPorTermino(
                termino,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idTuc"))).map(DtoTucResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoTucResponse> listarPorEstadoPaginado(Integer estado, int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoTucResponse> page = tucRepo.findByEstadoOptimizado(
                estado,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idTuc"))).map(DtoTucResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    // --- MÉTODOS ORIGINALES MANTENIDOS ---

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoTucResponse crearTuc(DtoTucRequest dto) {
        validarUnicidadTuc(dto.getNumTuc(), dto.getAnoTuc());
        Empadronamiento empa = validarYObtenerEmpadronamiento(dto.getIdEmpa());

        Tuc tuc = new Tuc();
        tuc.setNumTuc(dto.getNumTuc());
        tuc.setAnoTuc(dto.getAnoTuc());
        tuc.setEmpadronamiento(empa);
        tuc.setFecha_desde(dto.getFecha_desde());
        tuc.setFecha_hasta(dto.getFecha_desde().plusYears(1));

        return DtoTucResponse.fromEntity(tucRepo.save(tuc));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoTucResponse actualizarTuc(Long id, DtoTucRequest dto) {
        Tuc tucActual = tucRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("TUC no encontrado con ID: " + id));

        boolean cambioNumero = !tucActual.getNumTuc().equals(dto.getNumTuc());
        boolean cambioAnio = !tucActual.getAnoTuc().equals(dto.getAnoTuc());

        if (cambioNumero || cambioAnio) {
            validarUnicidadTuc(dto.getNumTuc(), dto.getAnoTuc());
            tucActual.setNumTuc(dto.getNumTuc());
            tucActual.setAnoTuc(dto.getAnoTuc());
        }

        if (dto.getFecha_desde() != null && !dto.getFecha_desde().equals(tucActual.getFecha_desde())) {
            tucActual.setFecha_desde(dto.getFecha_desde());
            tucActual.setFecha_hasta(dto.getFecha_desde().plusYears(1));
        }

        if (dto.getIdEmpa() != null && !dto.getIdEmpa().equals(tucActual.getEmpadronamiento().getIdEmpa())) {
            Empadronamiento nuevoEmpa = validarYObtenerEmpadronamiento(dto.getIdEmpa());
            tucActual.setEmpadronamiento(nuevoEmpa);
        }

        return DtoTucResponse.fromEntity(tucRepo.save(tucActual));
    }

    @Transactional(readOnly = true)
    public DtoTucResponse obtenerPorId(Long id) {
        return tucRepo.findById(id)
                .map(DtoTucResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("TUC no encontrado con ID: " + id));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoTucResponse cambiarEstado(Long id, DTOCambioEstado dto) {
        Tuc tuc = tucRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("TUC no encontrado"));

        if (tuc.getEstado() == 1 && dto.getEstado() == 0 &&
                (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank())) {
            throw new NegocioException("El detalle de baja es obligatorio.");
        }

        tuc.setEstado(dto.getEstado());
        tuc.setDetalle_baja(dto.getEstado() == 0 ? dto.getDetalle_baja() : null);

        return DtoTucResponse.fromEntity(tucRepo.save(tuc));
    }

    private void validarUnicidadTuc(Long numTuc, Year anoTuc) {
        if (tucRepo.existsByNumTucAndAnoTuc(numTuc, anoTuc)) {
            throw new NegocioException("El TUC N° " + numTuc + " y Año " + anoTuc + " ya se encuentra activo.");
        }
    }

    private Empadronamiento validarYObtenerEmpadronamiento(Long idEmpa) {
        Empadronamiento empa = empaRepo.findById(idEmpa)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado"));

        if (empa.getEstado() == 0) {
            throw new NegocioException("No se puede asignar TUC a un empadronamiento inactivo (De baja).");
        }
        return empa;
    }
}
