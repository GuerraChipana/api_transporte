package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Asociacion;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.AsociacionRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.EmpadronamientoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.TucRepository; // IMPORTANTE: Importar el repositorio de TUC
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmpadronamientoService {

    private final EmpadronamientoRepository empaRepo;
    private final VehiculoRepository vehiculoRepo;
    private final AsociacionRepository asociacionRepo;

    // 1. Inyectamos el repositorio de TUC
    private final TucRepository tucRepo;

    @Transactional
    public DtoEmpadronamientoResponse crearEmpad(DtoEmpadronamientoRequest dto) {
        // Validamos N° Padrón (pasamos null en ID porque es nuevo)
        validarNumeroPadron(dto.getNumEmpadronamiento(), null);

        // Validamos y obtenemos Vehículo (pasamos null en ID porque es nuevo)
        Vehiculo vehiculo = validarYObtenerVehiculo(dto.getIdVehiculo(), null);

        // Validamos y obtenemos Asociación
        Asociacion asociacion = validarYObtenerAsociacion(dto.getIdAsociacion());

        Empadronamiento nuevo = new Empadronamiento();
        nuevo.setNumEmpadronamiento(dto.getNumEmpadronamiento());
        nuevo.setVehiculo(vehiculo);
        nuevo.setAsociacion(asociacion);
        // El estado por defecto es 1 en la entidad, pero lo aseguramos
        nuevo.setEstado(1);

        return DtoEmpadronamientoResponse.fromEntity(empaRepo.save(nuevo));
    }

    @Transactional
    public DtoEmpadronamientoResponse actualizarEmpad(Long id, DtoEmpadronamientoRequest dto) {
        Empadronamiento empaActual = empaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado con ID: " + id));

        // A. Validar cambio de N° Padrón
        if (dto.getNumEmpadronamiento() != null
                && !dto.getNumEmpadronamiento().equals(empaActual.getNumEmpadronamiento())) {
            // Pasamos 'id' para que la validación ignore este mismo registro
            validarNumeroPadron(dto.getNumEmpadronamiento(), id);
            empaActual.setNumEmpadronamiento(dto.getNumEmpadronamiento());
        }

        // B. Validar cambio de Vehículo
        if (dto.getIdVehiculo() != null && !dto.getIdVehiculo().equals(empaActual.getVehiculo().getIdVehi())) {
            // Pasamos 'id' para verificar conflictos excluyendo el actual
            Vehiculo nuevoVehiculo = validarYObtenerVehiculo(dto.getIdVehiculo(), id);
            empaActual.setVehiculo(nuevoVehiculo);
        }

        // C. Validar cambio de Asociación
        if (dto.getIdAsociacion() != null && !dto.getIdAsociacion().equals(empaActual.getAsociacion().getIdAsoci())) {
            Asociacion nuevaAsociacion = validarYObtenerAsociacion(dto.getIdAsociacion());
            empaActual.setAsociacion(nuevaAsociacion);
        }

        return DtoEmpadronamientoResponse.fromEntity(empaRepo.save(empaActual));
    }

    public List<DtoEmpadronamientoResponse> listar() {
        return empaRepo.findAll().stream()
                .map(DtoEmpadronamientoResponse::fromEntity).toList();
    }

    public DtoEmpadronamientoResponse obtenerPorId(Long id) {
        return empaRepo.findById(id)
                .map(DtoEmpadronamientoResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado con ID: " + id));
    }

    @Transactional
    public DtoEmpadronamientoResponse cambiarEstado(Long id, DTOCambioEstado dto) {
        Empadronamiento empa = empaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado"));

        // 2. Agregamos las reglas de negocio al intentar dar de baja (estado 0)
        if (empa.getEstado() == 1 && dto.getEstado() == 0) {

            // Regla A: Exigir detalle de baja
            if (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank()) {
                throw new NegocioException("El detalle de baja es obligatorio al desactivar el empadronamiento.");
            }

            // Regla B: Impedir baja si existe un TUC activo asociado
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
            // Si hay un ID para excluir (update) y coincide con el encontrado, no es error.
            if (idExcluir != null && ocupado.get().getIdEmpa().equals(idExcluir)) {
                return;
            }
            // Si llegamos aquí, es un conflicto real
            String placa = ocupado.get().getVehiculo().getPlaca();
            throw new NegocioException("El N° de Padrón " + nEmpadronamiento +
                    " ya está activo y pertenece al vehículo con placa: " + placa);
        }
    }

    private Vehiculo validarYObtenerVehiculo(Long idVehiculo, Long idEmpadronamientoExcluir) {
        Vehiculo v = vehiculoRepo.findById(idVehiculo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado con ID: " + idVehiculo));

        if (v.getEstado() == 0) {
            throw new NegocioException("El vehículo placa " + v.getPlaca() + " está inactivo.");
        }

        // Verificamos si este vehículo ya tiene OTRO padrón activo
        Optional<Empadronamiento> existente = empaRepo.findByVehiculo_IdVehiAndEstado(idVehiculo, 1);

        if (existente.isPresent()) {
            // Si estamos actualizando, permitimos que el vehículo tenga SU PROPIO padrón
            // actual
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