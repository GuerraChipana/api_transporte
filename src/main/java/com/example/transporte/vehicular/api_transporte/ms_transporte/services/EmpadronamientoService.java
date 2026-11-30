package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.config.util.PaginacionUtil;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Asociacion;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.AsociacionRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.EmpadronamientoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.TucRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmpadronamientoService {

    private final EmpadronamientoRepository empaRepo;
    private final VehiculoRepository vehiculoRepo;
    private final AsociacionRepository asociacionRepo;
    private final TucRepository tucRepo;

    // --- MÉTODOS DE PAGINACIÓN LIMPIA ---

    @Transactional(readOnly = true)
    public PaginaResponse<DtoEmpadronamientoResponse> listarPaginado(int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoEmpadronamientoResponse> page = empaRepo.findAllOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idEmpa")))
                .map(DtoEmpadronamientoResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoEmpadronamientoResponse> listarActivosPaginado(int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoEmpadronamientoResponse> page = empaRepo.findAllActivosOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idEmpa")))
                .map(DtoEmpadronamientoResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoEmpadronamientoResponse> buscarPaginado(String termino, int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoEmpadronamientoResponse> page = empaRepo.buscarPorTermino(
                termino,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idEmpa")))
                .map(DtoEmpadronamientoResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoEmpadronamientoResponse> listarPorEstadoPaginado(Integer estado, int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoEmpadronamientoResponse> page = empaRepo.findByEstadoOptimizado(
                estado,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "idEmpa")))
                .map(DtoEmpadronamientoResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    // --- MÉTODOS DE ESCRITURA Y VALIDACIONES (MANTENIDOS) ---

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoEmpadronamientoResponse crearEmpad(DtoEmpadronamientoRequest dto) {
        validarNumeroPadron(dto.getNumEmpadronamiento(), null);
        Vehiculo vehiculo = validarYObtenerVehiculo(dto.getIdVehiculo(), null);
        Asociacion asociacion = validarYObtenerAsociacion(dto.getIdAsociacion());

        Empadronamiento nuevo = new Empadronamiento();
        nuevo.setNumEmpadronamiento(dto.getNumEmpadronamiento());
        nuevo.setVehiculo(vehiculo);
        nuevo.setAsociacion(asociacion);
        nuevo.setEstado(1);

        return DtoEmpadronamientoResponse.fromEntity(empaRepo.save(nuevo));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoEmpadronamientoResponse actualizarEmpad(Long id, DtoEmpadronamientoRequest dto) {
        Empadronamiento empaActual = empaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado con ID: " + id));

        if (dto.getNumEmpadronamiento() != null
                && !dto.getNumEmpadronamiento().equals(empaActual.getNumEmpadronamiento())) {
            validarNumeroPadron(dto.getNumEmpadronamiento(), id);
            empaActual.setNumEmpadronamiento(dto.getNumEmpadronamiento());
        }

        if (dto.getIdVehiculo() != null && !dto.getIdVehiculo().equals(empaActual.getVehiculo().getIdVehi())) {
            Vehiculo nuevoVehiculo = validarYObtenerVehiculo(dto.getIdVehiculo(), id);
            empaActual.setVehiculo(nuevoVehiculo);
        }

        if (dto.getIdAsociacion() != null && !dto.getIdAsociacion().equals(empaActual.getAsociacion().getIdAsoci())) {
            Asociacion nuevaAsociacion = validarYObtenerAsociacion(dto.getIdAsociacion());
            empaActual.setAsociacion(nuevaAsociacion);
        }

        return DtoEmpadronamientoResponse.fromEntity(empaRepo.save(empaActual));
    }

    @Transactional(readOnly = true)
    public DtoEmpadronamientoResponse obtenerPorId(Long id) {
        return empaRepo.findById(id)
                .map(DtoEmpadronamientoResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado con ID: " + id));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoEmpadronamientoResponse cambiarEstado(Long id, DTOCambioEstado dto) {
        Empadronamiento empa = empaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado"));

        if (empa.getEstado() == 1 && dto.getEstado() == 0) {
            if (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank()) {
                throw new NegocioException("El detalle de baja es obligatorio al desactivar el empadronamiento.");
            }
            boolean tieneTucActivo = tucRepo.existsByEmpadronamiento_IdEmpaAndEstado(id, 1);
            if (tieneTucActivo) {
                throw new NegocioException(
                        "No se puede dar de baja el empadronamiento porque tiene un TUC activo asociado. Primero debe anular o dar de baja el TUC correspondiente.");
            }
        }

        empa.setEstado(dto.getEstado());
        empa.setDetalle_baja(dto.getEstado() == 0 ? dto.getDetalle_baja() : null);

        return DtoEmpadronamientoResponse.fromEntity(empaRepo.save(empa));
    }

    private void validarNumeroPadron(Long nEmpadronamiento, Long idExcluir) {
        Optional<Empadronamiento> ocupado = empaRepo.findBynumEmpadronamientoAndEstado(nEmpadronamiento, 1);

        if (ocupado.isPresent()) {
            if (idExcluir != null && ocupado.get().getIdEmpa().equals(idExcluir)) {
                return;
            }
            String placa = ocupado.get().getVehiculo().getPlaca();
            throw new NegocioException("El N° de Padrón " + nEmpadronamiento
                    + " ya está activo y pertenece al vehículo con placa: " + placa);
        }
    }

    private Vehiculo validarYObtenerVehiculo(Long idVehiculo, Long idEmpadronamientoExcluir) {
        Vehiculo v = vehiculoRepo.findById(idVehiculo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado con ID: " + idVehiculo));

        if (v.getEstado() == 0) {
            throw new NegocioException("El vehículo placa " + v.getPlaca() + " está inactivo.");
        }

        Optional<Empadronamiento> existente = empaRepo.findByVehiculo_IdVehiAndEstado(idVehiculo, 1);

        if (existente.isPresent()) {
            if (idEmpadronamientoExcluir != null && existente.get().getIdEmpa().equals(idEmpadronamientoExcluir)) {
                return v;
            }
            throw new NegocioException("El vehículo " + v.getPlaca() + " ya tiene un empadronamiento activo.");
        }
        return v;
    }

    private Asociacion validarYObtenerAsociacion(Long idAsociacion) {
        Asociacion a = asociacionRepo.findById(idAsociacion)
                .orElseThrow(
                        () -> new RecursoNoEncontradoException("Asociación no encontrada con ID: " + idAsociacion));

        if (a.getEstado() == 0) {
            throw new NegocioException("La asociación " + a.getNombre() + " está inactiva.");
        }
        return a;
    }
}
