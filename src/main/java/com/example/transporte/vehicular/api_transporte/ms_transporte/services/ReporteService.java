package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.alibaba.excel.EasyExcel;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora.DtoAseguradaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones.DtoAsociacionResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor.DtoConductorResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes.*;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiSeguros.DtoVehiSeguResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.time.ZoneId;
import java.util.List;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final VehiculoRepository vehiculoRepository;
    private final ConductorRepository conductorRepository;
    private final AsociacionRepository asociacionRepository;
    private final TucRepository tucRepository;
    private final PersonaRepository personaRepository;
    private final EmpadronamientoRepository empadronamientoRepository;
    private final AseguradoraRepository aseguradoraRepository;
    private final VehiculoSeguroRepository vehiculoSeguroRepository;

    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public void invalidarCacheDashboard() {
        // La actualización manual invalida ambos resúmenes antes de volver a consultarlos.
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "dashboardResumen")
    public DashboardResumenDto obtenerResumenDashboard() {
        return DashboardResumenDto.builder()
                .totalVehiculosActiv(vehiculoRepository.countByEstado(1))
                .totalConductoresActiv(conductorRepository.countByEstado(1))
                .totalAsociacionesActiv(asociacionRepository.countByEstado(1))
                .totalTucsActiv(tucRepository.countByEstado(1))
                .totalPersonasActiv(personaRepository.countByEstado(1))
                .totalAseguradorasActiv(aseguradoraRepository.countByEstado(1))
                .totalEmpadronamientosActiv(empadronamientoRepository.countByEstado(1))
                .totalVehiculosSegurosActiv(vehiculoSeguroRepository.countByEstado(1))
                .build();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "dashboardAnalitico")
    public DashboardAnaliticoDto obtenerDashboardAnalitico() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        LocalDate limite = hoy.plusDays(30);
        YearMonth mesActual = YearMonth.from(hoy);
        YearMonth primerMes = mesActual.minusMonths(11);
        LocalDateTime desde = primerMes.atDay(1).atStartOfDay();
        Map<String, Long> conteoPorMes = new HashMap<>();
        vehiculoRepository.contarRegistrosPorMes(desde).forEach(fila ->
                conteoPorMes.put(String.valueOf(fila[0]), ((Number) fila[1]).longValue()));
        DateTimeFormatter formatoMes = DateTimeFormatter.ofPattern("MMM yyyy", new Locale("es", "PE"));
        List<RegistroMensualDto> registrosPorMes = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            YearMonth mes = primerMes.plusMonths(i);
            String clave = mes.toString();
            String etiqueta = mes.format(formatoMes);
            registrosPorMes.add(RegistroMensualDto.builder()
                    .periodo(etiqueta.substring(0, 1).toUpperCase(new Locale("es", "PE")) + etiqueta.substring(1))
                    .cantidad(conteoPorMes.getOrDefault(clave, 0L))
                    .build());
        }

        long activos = vehiculoRepository.countByEstado(1)
                + conductorRepository.countByEstado(1)
                + asociacionRepository.countByEstado(1)
                + tucRepository.countByEstado(1)
                + personaRepository.countByEstado(1)
                + aseguradoraRepository.countByEstado(1)
                + empadronamientoRepository.countByEstado(1)
                + vehiculoSeguroRepository.countByEstado(1);

        long inactivos = vehiculoRepository.countByEstado(0)
                + conductorRepository.countByEstado(0)
                + asociacionRepository.countByEstado(0)
                + tucRepository.countByEstado(0)
                + personaRepository.countByEstado(0)
                + aseguradoraRepository.countByEstado(0)
                + empadronamientoRepository.countByEstado(0)
                + vehiculoSeguroRepository.countByEstado(0);

        long total = vehiculoRepository.count() + conductorRepository.count()
                + asociacionRepository.count() + tucRepository.count()
                + personaRepository.count() + aseguradoraRepository.count()
                + empadronamientoRepository.count() + vehiculoSeguroRepository.count();

        return DashboardAnaliticoDto.builder()
                .totalRegistros(total)
                .totalActivos(activos)
                .totalInactivos(inactivos)
                .conductoresLicenciaVigente(conductorRepository.contarLicenciasVigentes(1, hoy))
                .conductoresLicenciaVencida(conductorRepository.contarLicenciasVencidas(1, hoy))
                .tucsPorVencer30Dias(tucRepository.contarPorVencer(1, hoy, limite))
                .tucsVencidos(tucRepository.contarVencidos(1, hoy))
                .segurosPorVencer30Dias(vehiculoSeguroRepository.contarPorVencer(1, hoy, limite))
                .segurosVencidos(vehiculoSeguroRepository.contarVencidos(1, hoy))
                .vehiculosPorAsociacion(empadronamientoRepository.obtenerDistribucionPorAsociacion())
                .registrosPorMes(registrosPorMes)
                .comparacionModulos(Arrays.asList(
                        ComparacionModuloDto.builder().modulo("Vehículos").activos(vehiculoRepository.countByEstado(1)).inactivos(vehiculoRepository.countByEstado(0)).build(),
                        ComparacionModuloDto.builder().modulo("Conductores").activos(conductorRepository.countByEstado(1)).inactivos(conductorRepository.countByEstado(0)).build(),
                        ComparacionModuloDto.builder().modulo("Asociaciones").activos(asociacionRepository.countByEstado(1)).inactivos(asociacionRepository.countByEstado(0)).build(),
                        ComparacionModuloDto.builder().modulo("TUC").activos(tucRepository.countByEstado(1)).inactivos(tucRepository.countByEstado(0)).build(),
                        ComparacionModuloDto.builder().modulo("Personas").activos(personaRepository.countByEstado(1)).inactivos(personaRepository.countByEstado(0)).build(),
                        ComparacionModuloDto.builder().modulo("Aseguradoras").activos(aseguradoraRepository.countByEstado(1)).inactivos(aseguradoraRepository.countByEstado(0)).build(),
                        ComparacionModuloDto.builder().modulo("Empadronamientos").activos(empadronamientoRepository.countByEstado(1)).inactivos(empadronamientoRepository.countByEstado(0)).build(),
                        ComparacionModuloDto.builder().modulo("Seguros").activos(vehiculoSeguroRepository.countByEstado(1)).inactivos(vehiculoSeguroRepository.countByEstado(0)).build()
                ))
                .build();
    }

    private <E, D> byte[] generarExcel(List<E> entidades, Function<E, D> mapper,
                                        Class<D> clazz, String nombreHoja) {
        List<D> listaExportar = entidades.stream().map(mapper).collect(Collectors.toList());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        EasyExcel.write(out, clazz).sheet(nombreHoja).doWrite(listaExportar);
        return out.toByteArray();
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelVehiculos() {
        return generarExcel(vehiculoRepository.findAll(),
                e -> VehiculoExcelDto.fromResponseDto(VehiculoResponseDto.fromEntity(e)),
                VehiculoExcelDto.class, "Vehiculos Registrados");
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelConductores() {
        return generarExcel(conductorRepository.findAll(),
                e -> ConductorExcelDto.fromResponseDto(DtoConductorResponse.fromEntity(e)),
                ConductorExcelDto.class, "Conductores Registrados");
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelEmpadronamientos() {
        return generarExcel(empadronamientoRepository.findAll(),
                e -> EmpadronamientoExcelDto.fromResponseDto(DtoEmpadronamientoResponse.fromEntity(e)),
                EmpadronamientoExcelDto.class, "Empadronamientos Registrados");
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelPersonas() {
        return generarExcel(personaRepository.findAll(),
                e -> PersonaExcelDto.fromResponseDto(PersonaResponseDto.fromEntity(e)),
                PersonaExcelDto.class, "Personas Registradas");
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelAsociaciones() {
        return generarExcel(asociacionRepository.findAll(),
                e -> AsociacionExcelDto.fromResponseDto(DtoAsociacionResponse.fromEntity(e)),
                AsociacionExcelDto.class, "Asociaciones Registradas");
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelAseguradoras() {
        return generarExcel(aseguradoraRepository.findAll(),
                e -> AseguradoraExcelDto.fromResponseDto(DtoAseguradaResponse.fromEntity(e)),
                AseguradoraExcelDto.class, "Aseguradoras Registradas");
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelTucs() {
        return generarExcel(tucRepository.findAll(),
                e -> TucExcelDto.fromResponseDto(DtoTucResponse.fromEntity(e)),
                TucExcelDto.class, "TUCs Registrados");
    }

    @Transactional(readOnly = true)
    public byte[] generarExcelVehiculosSeguros() {
        return generarExcel(vehiculoSeguroRepository.findAll(),
                e -> VehiSeguroExcelDto.fromResponseDto(DtoVehiSeguResponse.fromEntity(e)),
                VehiSeguroExcelDto.class, "Vehiculos Seguros Registrados");
    }
}
