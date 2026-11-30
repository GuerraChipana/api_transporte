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
import org.springframework.jdbc.core.JdbcTemplate;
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
import java.sql.Timestamp;
import java.util.List;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final JdbcTemplate jdbcTemplate;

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
        Map<String, long[]> conteos = obtenerConteosModulos();
        return DashboardResumenDto.builder()
                .totalVehiculosActiv(conteos.get("Vehículos")[0])
                .totalConductoresActiv(conteos.get("Conductores")[0])
                .totalAsociacionesActiv(conteos.get("Asociaciones")[0])
                .totalTucsActiv(conteos.get("TUC")[0])
                .totalPersonasActiv(conteos.get("Personas")[0])
                .totalAseguradorasActiv(conteos.get("Aseguradoras")[0])
                .totalEmpadronamientosActiv(conteos.get("Empadronamientos")[0])
                .totalVehiculosSegurosActiv(conteos.get("Seguros")[0])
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
        Map<String, Long> conteoPorMes = obtenerRegistrosPorMes(desde);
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

        Map<String, long[]> conteos = obtenerConteosModulos();
        Map<String, Object> vigencias = obtenerConteosVigencias(hoy, limite);
        long activos = conteos.values().stream().mapToLong(v -> v[0]).sum();
        long inactivos = conteos.values().stream().mapToLong(v -> v[1]).sum();
        long total = conteos.values().stream().mapToLong(v -> v[2]).sum();

        return DashboardAnaliticoDto.builder()
                .totalRegistros(total)
                .totalActivos(activos)
                .totalInactivos(inactivos)
                .conductoresLicenciaVigente(numero(vigencias, "conductores_licencia_vigente"))
                .conductoresLicenciaVencida(numero(vigencias, "conductores_licencia_vencida"))
                .tucsPorVencer30Dias(numero(vigencias, "tuc_por_vencer"))
                .tucsVencidos(numero(vigencias, "tuc_vencidos"))
                .segurosPorVencer30Dias(numero(vigencias, "seguros_por_vencer"))
                .segurosVencidos(numero(vigencias, "seguros_vencidos"))
                .vehiculosPorAsociacion(empadronamientoRepository.obtenerDistribucionPorAsociacion())
                .registrosPorMes(registrosPorMes)
                .comparacionModulos(construirComparacion(conteos))
                .build();
    }

    /**
     * Consolida los seis indicadores de vigencia en una sola ida a MySQL.
     * Conserva los mismos límites de fecha usados por los repositorios.
     */
    private Map<String, Object> obtenerConteosVigencias(LocalDate hoy, LocalDate limite) {
        String sql = """
                SELECT
                  (SELECT COUNT(*) FROM conductores WHERE estado = 1 AND fecha_hasta >= ?) conductores_licencia_vigente,
                  (SELECT COUNT(*) FROM conductores WHERE estado = 1 AND fecha_hasta < ?) conductores_licencia_vencida,
                  (SELECT COUNT(*) FROM tuc WHERE estado = 1 AND fecha_hasta BETWEEN ? AND ?) tuc_por_vencer,
                  (SELECT COUNT(*) FROM tuc WHERE estado = 1 AND fecha_hasta < ?) tuc_vencidos,
                  (SELECT COUNT(*) FROM vehiculo_seguros WHERE estado = 1 AND fecha_vigencia_hasta BETWEEN ? AND ?) seguros_por_vencer,
                  (SELECT COUNT(*) FROM vehiculo_seguros WHERE estado = 1 AND fecha_vigencia_hasta < ?) seguros_vencidos
                """;
        return jdbcTemplate.queryForMap(sql, hoy, hoy, hoy, limite, hoy, hoy, limite, hoy);
    }

    private Long numero(Map<String, Object> valores, String clave) {
        Object valor = valores.get(clave);
        return valor instanceof Number ? ((Number) valor).longValue() : 0L;
    }

    /**
     * Obtiene totales, activos e inactivos de los ocho módulos en una sola consulta.
     * Evita repetir COUNT(*)/COUNT_BY_ESTADO en cada indicador del dashboard.
     */
    private Map<String, long[]> obtenerConteosModulos() {
        String sql = """
                SELECT 'Vehículos' modulo,
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0) activos,
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0) inactivos,
                       COUNT(*) total FROM vehiculos
                UNION ALL SELECT 'Conductores',
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0), COUNT(*) FROM conductores
                UNION ALL SELECT 'Asociaciones',
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0), COUNT(*) FROM asociaciones
                UNION ALL SELECT 'TUC',
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0), COUNT(*) FROM tuc
                UNION ALL SELECT 'Personas',
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0), COUNT(*) FROM personas
                UNION ALL SELECT 'Aseguradoras',
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0), COUNT(*) FROM aseguradoras
                UNION ALL SELECT 'Empadronamientos',
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0), COUNT(*) FROM empadronamientos
                UNION ALL SELECT 'Seguros',
                       COALESCE(SUM(CASE WHEN estado = 1 THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN estado = 0 THEN 1 ELSE 0 END), 0), COUNT(*) FROM vehiculo_seguros
                """;
        Map<String, long[]> resultado = new HashMap<>();
        jdbcTemplate.queryForList(sql).forEach(fila -> resultado.put(
                String.valueOf(fila.get("modulo")),
                new long[] {
                        ((Number) fila.get("activos")).longValue(),
                        ((Number) fila.get("inactivos")).longValue(),
                        ((Number) fila.get("total")).longValue()
                }));
        return resultado;
    }

    /** Agrega los registros de los ocho módulos por mes en una única consulta. */
    private Map<String, Long> obtenerRegistrosPorMes(LocalDateTime desde) {
        String sql = """
                SELECT periodo, SUM(cantidad) cantidad
                FROM (
                    SELECT DATE_FORMAT(fecha_creacion, '%Y-%m') periodo, COUNT(*) cantidad
                    FROM vehiculos WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                    UNION ALL SELECT DATE_FORMAT(fecha_creacion, '%Y-%m'), COUNT(*)
                    FROM conductores WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                    UNION ALL SELECT DATE_FORMAT(fecha_creacion, '%Y-%m'), COUNT(*)
                    FROM asociaciones WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                    UNION ALL SELECT DATE_FORMAT(fecha_creacion, '%Y-%m'), COUNT(*)
                    FROM tuc WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                    UNION ALL SELECT DATE_FORMAT(fecha_creacion, '%Y-%m'), COUNT(*)
                    FROM personas WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                    UNION ALL SELECT DATE_FORMAT(fecha_creacion, '%Y-%m'), COUNT(*)
                    FROM aseguradoras WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                    UNION ALL SELECT DATE_FORMAT(fecha_creacion, '%Y-%m'), COUNT(*)
                    FROM empadronamientos WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                    UNION ALL SELECT DATE_FORMAT(fecha_creacion, '%Y-%m'), COUNT(*)
                    FROM vehiculo_seguros WHERE fecha_creacion >= ? GROUP BY DATE_FORMAT(fecha_creacion, '%Y-%m')
                ) registros
                GROUP BY periodo
                """;
        Timestamp inicio = Timestamp.valueOf(desde);
        List<Map<String, Object>> filas = jdbcTemplate.queryForList(sql,
                inicio, inicio, inicio, inicio, inicio, inicio, inicio, inicio);
        Map<String, Long> resultado = new HashMap<>();
        filas.forEach(fila -> resultado.put(String.valueOf(fila.get("periodo")),
                ((Number) fila.get("cantidad")).longValue()));
        return resultado;
    }

    private List<ComparacionModuloDto> construirComparacion(Map<String, long[]> conteos) {
        List<String> modulos = Arrays.asList("Vehículos", "Conductores", "Asociaciones", "TUC",
                "Personas", "Aseguradoras", "Empadronamientos", "Seguros");
        return modulos.stream().map(modulo -> {
            long[] valores = conteos.getOrDefault(modulo, new long[] {0L, 0L, 0L});
            return ComparacionModuloDto.builder()
                    .modulo(modulo).activos(valores[0]).inactivos(valores[1]).build();
        }).collect(Collectors.toList());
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
