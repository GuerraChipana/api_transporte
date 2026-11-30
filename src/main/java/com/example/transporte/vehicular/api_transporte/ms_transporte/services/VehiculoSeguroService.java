package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.config.util.PaginacionUtil;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.comunes.PaginaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResquest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Aseguradora;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.AseguradoraRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoSeguroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VehiculoSeguroService {

    private final VehiculoSeguroRepository vSeguroRepo;
    private final VehiculoRepository vehiculoRepo;
    private final AseguradoraRepository aseguradoraRepo;

    // --- MÉTODOS DE PAGINACIÓN LIMPIA ---

    @Transactional(readOnly = true)
    public PaginaResponse<DtoVehiSeguResponse> listarSegurosPaginados(int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoVehiSeguResponse> page = vSeguroRepo.findAllOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "id_vehseg")))
                .map(DtoVehiSeguResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoVehiSeguResponse> listarActivosPaginados(int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoVehiSeguResponse> page = vSeguroRepo.findAllActivosOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "id_vehseg")))
                .map(DtoVehiSeguResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoVehiSeguResponse> buscarSegurosPaginados(String termino, int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoVehiSeguResponse> page = vSeguroRepo.buscarPorTermino(
                termino,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "id_vehseg")))
                .map(DtoVehiSeguResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<DtoVehiSeguResponse> listarPorEstadoPaginados(Integer estado, int pagina, int tamano) {
        PaginacionUtil.validar(pagina, tamano);
        Page<DtoVehiSeguResponse> page = vSeguroRepo.findByEstadoOptimizado(
                estado,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.ASC, "id_vehseg")))
                .map(DtoVehiSeguResponse::fromEntity);
        return new PaginaResponse<>(page);
    }

    // --- MÉTODOS DE ESCRITURA (CREAR, ACTUALIZAR, ESTADO) ---

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoVehiSeguResponse crearVehiSeguro(DtoVehiSeguResquest dto) {
        if (dto.getNumPoliza() != null && !dto.getNumPoliza().isEmpty()) {
            if (vSeguroRepo.findByNumPoliza(dto.getNumPoliza()).isPresent()) {
                throw new NegocioException("El número de póliza " + dto.getNumPoliza() + " ya está registrado.");
            }
        }
        Vehiculo vehiculo = vehiculoRepo.findById(dto.getIdVehiculo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado"));
        Aseguradora aseguradora = aseguradoraRepo.findById(dto.getIdAseguradora())
                .orElseThrow(() -> new RecursoNoEncontradoException("Aseguradora no encontrada"));

        if (vehiculo.getEstado() == 0)
            throw new NegocioException("El vehículo está inactivo.");
        if (aseguradora.getEstado() == 0)
            throw new NegocioException("La aseguradora está inactiva.");

        VehiculoSeguro seguro = new VehiculoSeguro();
        seguro.setVehiculo(vehiculo);
        seguro.setAseguradora(aseguradora);
        seguro.setNumPoliza(dto.getNumPoliza());
        seguro.setFecha_vigencia_desde(dto.getFecha_vigencia_desde());
        seguro.setFecha_vigencia_hasta(dto.getFecha_vigencia_hasta());
        seguro.setEstado_vencimiento(calcularEstadoVencimiento(dto.getFecha_vigencia_hasta()));
        seguro.setEstado(1);

        return DtoVehiSeguResponse.fromEntity(vSeguroRepo.save(seguro));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoVehiSeguResponse actualizarVehiSeguro(Long id, DtoVehiSeguResquest dto) {
        VehiculoSeguro seguroActual = vSeguroRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Seguro no encontrado"));

        if (dto.getNumPoliza() != null && !dto.getNumPoliza().equals(seguroActual.getNumPoliza())) {
            Optional<VehiculoSeguro> existePoliza = vSeguroRepo.findByNumPoliza(dto.getNumPoliza());
            if (existePoliza.isPresent()) {
                throw new NegocioException(
                        "El número de póliza " + dto.getNumPoliza() + " ya existe en otro registro.");
            }
            seguroActual.setNumPoliza(dto.getNumPoliza());
        }

        if (dto.getFecha_vigencia_desde() != null)
            seguroActual.setFecha_vigencia_desde(dto.getFecha_vigencia_desde());

        if (dto.getFecha_vigencia_hasta() != null) {
            seguroActual.setFecha_vigencia_hasta(dto.getFecha_vigencia_hasta());
            seguroActual.setEstado_vencimiento(calcularEstadoVencimiento(dto.getFecha_vigencia_hasta()));
        }

        if (dto.getIdVehiculo() != null && !dto.getIdVehiculo().equals(seguroActual.getVehiculo().getIdVehi())) {
            Vehiculo v = vehiculoRepo.findById(dto.getIdVehiculo())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado"));
            seguroActual.setVehiculo(v);
        }

        if (dto.getIdAseguradora() != null
                && !dto.getIdAseguradora().equals(seguroActual.getAseguradora().getIdAseg())) {
            Aseguradora a = aseguradoraRepo.findById(dto.getIdAseguradora())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Aseguradora no encontrada"));
            seguroActual.setAseguradora(a);
        }

        return DtoVehiSeguResponse.fromEntity(vSeguroRepo.save(seguroActual));
    }

    @Transactional(readOnly = true)
    public DtoVehiSeguResponse obtenerPorId(Long id) {
        return vSeguroRepo.findById(id)
                .map(DtoVehiSeguResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Seguro no encontrado"));
    }

    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoVehiSeguResponse cambiarEstado(Long id, DTOCambioEstado dto) {
        VehiculoSeguro seguro = vSeguroRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Seguro no encontrado"));

        if (seguro.getEstado() == 1 && dto.getEstado() == 0 &&
                (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank())) {
            throw new NegocioException("El detalle de baja es obligatorio.");
        }

        seguro.setEstado(dto.getEstado());
        seguro.setDetalle_baja(dto.getEstado() == 0 ? dto.getDetalle_baja() : null);

        return DtoVehiSeguResponse.fromEntity(vSeguroRepo.save(seguro));
    }

    private String calcularEstadoVencimiento(LocalDate fechaHasta) {
        if (fechaHasta == null)
            return "Desconocido";
        if (fechaHasta.isBefore(LocalDate.now())) {
            return "Vencido";
        }
        return "No Vencido";
    }
}
