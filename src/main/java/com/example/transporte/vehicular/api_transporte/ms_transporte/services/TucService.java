package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Empadronamiento;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Tuc;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.EmpadronamientoRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.TucRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TucService {

    private final TucRepository tucRepo;
    private final EmpadronamientoRepository empaRepo;

    @Transactional
    public DtoTucResponse crearTuc(DtoTucRequest dto) {
        // A. Validar que no exista (Número + Año)
        validarUnicidadTuc(dto.getNumTuc(), dto.getAnoTuc());

        // B. Validar y obtener Empadronamiento Activo
        Empadronamiento empa = validarYObtenerEmpadronamiento(dto.getIdEmpa());

        // C. Crear Entidad
        Tuc tuc = new Tuc();
        tuc.setNumTuc(dto.getNumTuc());
        tuc.setAnoTuc(dto.getAnoTuc());
        tuc.setEmpadronamiento(empa);
        tuc.setFecha_desde(dto.getFecha_desde());

        tuc.setFecha_hasta(dto.getFecha_desde().plusYears(1));

        // Nota: 'estado_vigencia' se calcula solo por el @PrePersist de la entidad
        return DtoTucResponse.fromEntity(tucRepo.save(tuc));
    }

    @Transactional
    public DtoTucResponse actualizarTuc(Long id, DtoTucRequest dto) {
        Tuc tucActual = tucRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("TUC no encontrado con ID: " + id));

        // A. VALIDAR CAMBIO DE NÚMERO O AÑO
        boolean cambioNumero = !tucActual.getNumTuc().equals(dto.getNumTuc());
        boolean cambioAnio = !tucActual.getAnoTuc().equals(dto.getAnoTuc());

        if (cambioNumero || cambioAnio) {
            // Solo validamos unicidad si los datos críticos cambiaron
            validarUnicidadTuc(dto.getNumTuc(), dto.getAnoTuc());
            tucActual.setNumTuc(dto.getNumTuc());
            tucActual.setAnoTuc(dto.getAnoTuc());
        }

        // B. VALIDAR CAMBIO DE FECHAS
        if (dto.getFecha_desde() != null && !dto.getFecha_desde().equals(tucActual.getFecha_desde())) {
            tucActual.setFecha_desde(dto.getFecha_desde());
            tucActual.setFecha_hasta(dto.getFecha_desde().plusYears(1));
            // @PreUpdate en la entidad actualizará el estado de vigencia
        }

        // C. VALIDAR CAMBIO DE EMPADRONAMIENTO
        if (dto.getIdEmpa() != null && !dto.getIdEmpa().equals(tucActual.getEmpadronamiento().getIdEmpa())) {
            Empadronamiento nuevoEmpa = validarYObtenerEmpadronamiento(dto.getIdEmpa());
            tucActual.setEmpadronamiento(nuevoEmpa);
        }

        return DtoTucResponse.fromEntity(tucRepo.save(tucActual));
    }

    public List<DtoTucResponse> listar() {
        return tucRepo.findAll().stream()
                .map(DtoTucResponse::fromEntity)
                .toList();
    }

    public DtoTucResponse obtenerPorId(Long id) {
        return tucRepo.findById(id)
                .map(DtoTucResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("TUC no encontrado con ID: " + id));
    }

    @Transactional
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

    // Valida si la combinación Número + Año ya existe.

    private void validarUnicidadTuc(Long numTuc, Year anoTuc) {
        if (tucRepo.existsByNumTucAndAnoTuc(numTuc, anoTuc)) {
            throw new NegocioException("El TUC N° " + numTuc +
                    " y Año " + anoTuc + " ya se encuentra activos.");
        }
    }

    // Busca el empadronamiento y valida que no esté dado de baja.
    private Empadronamiento validarYObtenerEmpadronamiento(Long idEmpa) {
        Empadronamiento empa = empaRepo.findById(idEmpa)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empadronamiento no encontrado"));

        if (empa.getEstado() == 0) {
            throw new NegocioException("No se puede asignar TUC a un empadronamiento inactivo (De baja).");
        }
        return empa;
    }
}