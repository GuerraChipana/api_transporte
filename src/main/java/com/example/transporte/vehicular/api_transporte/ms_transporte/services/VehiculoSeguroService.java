package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResquest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Aseguradora;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.VehiculoSeguro;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.AseguradoraRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoSeguroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VehiculoSeguroService {

    private final VehiculoSeguroRepository vSeguroRepo;
    private final VehiculoRepository vehiculoRepo;
    private final AseguradoraRepository aseguradoraRepo;

    // --- 1. CREAR SEGURO ---
    @Transactional
    public DtoVehiSeguResponse crearVehiSeguro(DtoVehiSeguResquest dto) {

        // A. Validar que la Póliza no exista ya (si el dato no es nulo)
        if (dto.getNumPoliza() != null && !dto.getNumPoliza().isEmpty()) {
            if (vSeguroRepo.findByNumPoliza(dto.getNumPoliza()).isPresent()) {
                throw new NegocioException("El número de póliza " + dto.getNumPoliza() + " ya está registrado.");
            }
        }
        // B. Validar Existencia de Vehículo y Aseguradora
        Vehiculo vehiculo = vehiculoRepo.findById(dto.getIdVehiculo())
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado"));

        Aseguradora aseguradora = aseguradoraRepo.findById(dto.getIdAseguradora())
                .orElseThrow(() -> new RecursoNoEncontradoException("Aseguradora no encontrada"));

        // C. Validar Estados
        if (vehiculo.getEstado() == 0)
            throw new NegocioException("El vehículo está inactivo.");
        if (aseguradora.getEstado() == 0)
            throw new NegocioException("La aseguradora está inactiva.");

        // D. Crear Entidad
        VehiculoSeguro seguro = new VehiculoSeguro();
        seguro.setVehiculo(vehiculo);
        seguro.setAseguradora(aseguradora);
        seguro.setNumPoliza(dto.getNumPoliza());
        seguro.setFecha_vigencia_desde(dto.getFecha_vigencia_desde());
        seguro.setFecha_vigencia_hasta(dto.getFecha_vigencia_hasta());
        // E. Calcular estado automáticamente
        seguro.setEstado_vencimiento(calcularEstadoVencimiento(dto.getFecha_vigencia_hasta()));
        seguro.setEstado(1);

        return DtoVehiSeguResponse.fromEntity(vSeguroRepo.save(seguro));
    }

    // --- 2. ACTUALIZAR SEGURO ---
    @Transactional
    public DtoVehiSeguResponse actualizarVehiSeguro(Long id, DtoVehiSeguResquest dto) {
        VehiculoSeguro seguroActual = vSeguroRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Seguro no encontrado"));

        // A. Validar cambio de Póliza (evitar duplicados)
        if (dto.getNumPoliza() != null && !dto.getNumPoliza().equals(seguroActual.getNumPoliza())) {
            Optional<VehiculoSeguro> existePoliza = vSeguroRepo.findByNumPoliza(dto.getNumPoliza());
            if (existePoliza.isPresent()) {
                throw new NegocioException("El número de póliza " + dto.getNumPoliza() + " ya existe en otro registro.");
            }
            seguroActual.setNumPoliza(dto.getNumPoliza());
        }

        // B. Actualizar Fechas y Recalcular Vencimiento
        if (dto.getFecha_vigencia_desde() != null)
            seguroActual.setFecha_vigencia_desde(dto.getFecha_vigencia_desde());

        if (dto.getFecha_vigencia_hasta() != null) {
            seguroActual.setFecha_vigencia_hasta(dto.getFecha_vigencia_hasta());
            // IMPORTANTE: Recalcular si está vencido o no al cambiar la fecha
            seguroActual.setEstado_vencimiento(calcularEstadoVencimiento(dto.getFecha_vigencia_hasta()));
        }

        // C. Actualizar Vehículo (si cambia)
        if (dto.getIdVehiculo() != null && !dto.getIdVehiculo().equals(seguroActual.getVehiculo().getIdVehi())) {
            Vehiculo v = vehiculoRepo.findById(dto.getIdVehiculo())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado"));
            seguroActual.setVehiculo(v);
        }

        // D. Actualizar Aseguradora (si cambia)
        if (dto.getIdAseguradora() != null
                && !dto.getIdAseguradora().equals(seguroActual.getAseguradora().getIdAseg())) {
            Aseguradora a = aseguradoraRepo.findById(dto.getIdAseguradora())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Aseguradora no encontrada"));
            seguroActual.setAseguradora(a);
        }

        return DtoVehiSeguResponse.fromEntity(vSeguroRepo.save(seguroActual));
    }

    // --- 3. LISTAR TODOS ---
    public List<DtoVehiSeguResponse> listar() {
        return vSeguroRepo.findAll().stream()
                .map(DtoVehiSeguResponse::fromEntity)
                .toList();
    }

    // --- 4. OBTENER POR ID ---
    public DtoVehiSeguResponse obtenerPorId(Long id) {
        return vSeguroRepo.findById(id)
                .map(DtoVehiSeguResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Seguro no encontrado"));
    }

    // --- 5. CAMBIAR ESTADO ---
    @Transactional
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

    // --- METODO PRIVADO: CALCULAR VENCIMIENTO ---
    private String calcularEstadoVencimiento(LocalDate fechaHasta) {
        if (fechaHasta == null)
            return "Desconocido";

        // Si la fecha límite es ANTES de hoy -> Vencido
        if (fechaHasta.isBefore(LocalDate.now())) {
            return "Vencido";
        }
        return "No Vencido";
    }
}