package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes.DashboardResumenDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    // --- 1. ENDPOINT PARA EL DASHBOARD ---
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResumenDto> obtenerDatosDashboard() {
        return ResponseEntity.ok(reporteService.obtenerResumenDashboard());
    }

    // --- 2. ENDPOINTS PARA DESCARGAR EXCEL ---

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/vehiculos")
    public ResponseEntity<byte[]> exportarVehiculosExcel() {
        byte[] excelContent = reporteService.generarExcelVehiculos();
        return construirRespuestaExcel(excelContent, "Reporte_Vehiculos.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/conductores")
    public ResponseEntity<byte[]> exportarConductoresExcel() {
        byte[] excelContent = reporteService.generarExcelConductores();
        return construirRespuestaExcel(excelContent, "Reporte_Conductores.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/empadronamientos")
    public ResponseEntity<byte[]> exportarEmpadronamientosExcel() {
        byte[] excelContent = reporteService.generarExcelEmpadronamientos();
        return construirRespuestaExcel(excelContent, "Reporte_Empadronamientos.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/personas")
    public ResponseEntity<byte[]> exportarPersonasExcel() {
        byte[] excelContent = reporteService.generarExcelPersonas();
        return construirRespuestaExcel(excelContent, "Reporte_Personas.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/asociaciones")
    public ResponseEntity<byte[]> exportarAsociacionesExcel() {
        byte[] excelContent = reporteService.generarExcelAsociaciones();
        return construirRespuestaExcel(excelContent, "Reporte_Asociaciones.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/aseguradoras")
    public ResponseEntity<byte[]> exportarAseguradorasExcel() {
        byte[] excelContent = reporteService.generarExcelAseguradoras();
        return construirRespuestaExcel(excelContent, "Reporte_Aseguradoras.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/tucs")
    public ResponseEntity<byte[]> exportarTucsExcel() {
        byte[] excelContent = reporteService.generarExcelTucs();
        return construirRespuestaExcel(excelContent, "Reporte_TUCs.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/vehiculos-seguros")
    public ResponseEntity<byte[]> exportarVehiculosSegurosExcel() {
        byte[] excelContent = reporteService.generarExcelVehiculosSeguros();
        return construirRespuestaExcel(excelContent, "Reporte_Vehiculos_Seguros.xlsx");
    }

    // --- 3. MÉTODO DE AYUDA PARA LAS CABECERAS HTTP ---
    // Esto evita que repitas el mismo código de configuración en cada endpoint
    private ResponseEntity<byte[]> construirRespuestaExcel(byte[] contenido, String nombreArchivo) {
        HttpHeaders headers = new HttpHeaders();
        // Tipo de contenido oficial para archivos .xlsx
        headers.setContentType(
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        // Forzamos la descarga y le asignamos el nombre al archivo
        headers.setContentDispositionFormData("attachment", nombreArchivo);

        // Retornamos el archivo con un status 200 OK
        return new ResponseEntity<>(contenido, headers, HttpStatus.OK);
    }
}
