package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor.DtoConductorRequest;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor.DtoConductorResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Conductor;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.ConductorRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.PersonaRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConductorService {

    private final ConductorRepository conductorRepo;
    private final PersonaRepository personaRepo;
    private final VehiculoRepository vehiculoRepo;

    // --- 1. LISTAR ---
    @Transactional(readOnly = true)
    public List<DtoConductorResponse> listar() {
        return conductorRepo.findAll().stream()
                .map(DtoConductorResponse::fromEntity)
                .toList();
    }

    // --- 2. OBTENER POR ID ---
    @Transactional(readOnly = true)
    public DtoConductorResponse obtenerPorId(Long id) {
        return conductorRepo.findById(id)
                .map(DtoConductorResponse::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Conductor no encontrado con ID: " + id));
    }

    // --- 3. CREAR (Incluye asignación de vehículos) ---
    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoConductorResponse crear(DtoConductorRequest dto) {
        Persona persona = personaRepo.findById(dto.getIdPers())
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada"));

        if (persona.getEstado() == 0)
            throw new NegocioException("La persona seleccionada está inactiva.");
        if (conductorRepo.existsByPersona_IdPers(dto.getIdPers()))
            throw new NegocioException("Esta persona ya es conductor.");
        if (conductorRepo.findByNumLicencia(dto.getNumLicencia()).isPresent())
            throw new NegocioException("Licencia duplicada.");

        Conductor c = new Conductor();
        c.setPersona(persona);
        c.setNumLicencia(dto.getNumLicencia());
        c.setFecha_desde(dto.getFecha_desde());
        c.setFecha_hasta(dto.getFecha_hasta());
        c.setCategoria(dto.getCategoria());
        c.setRestriccion(dto.getRestriccion());
        c.setGrupSangre(dto.getGrupSangre());
        // Guardamos primero para tener ID
        Conductor conductorGuardado = conductorRepo.save(c);

        // Si hay vehículos, los asignamos masivamente
        if (dto.getVehiculos() != null && !dto.getVehiculos().isEmpty()) {
            actualizarRelacionesVehiculos(conductorGuardado, dto.getVehiculos());
        }

        // Retornamos la entidad refrescada (opcionalmente podrías hacer un findById
        // para asegurar traer relaciones)
        return DtoConductorResponse.fromEntity(conductorGuardado);
    }

    // --- 4. ACTUALIZAR (Incluye reemplazo de vehículos) ---
    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoConductorResponse actualizar(Long id, DtoConductorRequest dto) {
        Conductor c = conductorRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Conductor no encontrado"));

        if (dto.getNumLicencia() != null && !c.getNumLicencia().equals(dto.getNumLicencia())) {
            if (conductorRepo.existsByNumLicenciaAndIdConducNot(dto.getNumLicencia(), id)) {
                throw new NegocioException("Licencia duplicada en otro conductor.");
            }
            c.setNumLicencia(dto.getNumLicencia());
        }

        if (dto.getFecha_desde() != null)
            c.setFecha_desde(dto.getFecha_desde());
        if (dto.getFecha_hasta() != null)
            c.setFecha_hasta(dto.getFecha_hasta());
        if (dto.getCategoria() != null)
            c.setCategoria(dto.getCategoria());
        if (dto.getRestriccion() != null)
            c.setRestriccion(dto.getRestriccion());
        if (dto.getGrupSangre() != null)
            c.setGrupSangre(dto.getGrupSangre());

        // Guardamos cambios básicos
        conductorRepo.save(c);

        // LÓGICA MASIVA: Si la lista NO es nula (aunque esté vacía []), reemplazamos
        // relaciones
        if (dto.getVehiculos() != null) {
            // 1. Limpiamos relaciones anteriores
            // Iteramos sobre una copia para evitar ConcurrentModificationException
            List<Vehiculo> actuales = List.copyOf(c.getVehiculos());
            for (Vehiculo v : actuales) {
                v.getConductores().remove(c);
                vehiculoRepo.save(v);
            }
            c.getVehiculos().clear();

            // 2. Asignamos las nuevas (si la lista no está vacía)
            if (!dto.getVehiculos().isEmpty()) {
                actualizarRelacionesVehiculos(c, dto.getVehiculos());
            }
        }

        return DtoConductorResponse.fromEntity(conductorRepo.findById(id).orElseThrow());
    }

    // --- 5. CAMBIAR ESTADO ---
    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public DtoConductorResponse cambiarEstado(Long id, DTOCambioEstado dto) {
        Conductor c = conductorRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Conductor no encontrado"));

        if (c.getEstado() == 1 && dto.getEstado() == 0 &&
                (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank())) {
            throw new NegocioException("El detalle de baja es obligatorio.");
        }
        c.setEstado(dto.getEstado());
        c.setDetalle_baja(dto.getEstado() == 0 ? dto.getDetalle_baja() : null);

        return DtoConductorResponse.fromEntity(conductorRepo.save(c));
    }

    // =============================================================
    // MÉTODO PRIVADO AUXILIAR
    // =============================================================
    private void actualizarRelacionesVehiculos(Conductor conductor, List<Long> idsVehiculos) {
        List<Vehiculo> vehiculos = vehiculoRepo.findAllById(idsVehiculos);

        if (vehiculos.size() != idsVehiculos.size()) {
            throw new NegocioException("Uno o más vehículos indicados no existen.");
        }

        for (Vehiculo v : vehiculos) {
            if (v.getEstado() == 0) {
                throw new NegocioException("El vehículo placa " + v.getPlaca() + " está inactivo.");
            }
            // Asignación bidireccional
            v.getConductores().add(conductor);
            vehiculoRepo.save(v); // Guardamos el vehículo (dueño de la relación)
        }
    }
}
