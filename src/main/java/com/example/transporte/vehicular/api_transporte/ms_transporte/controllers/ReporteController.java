package com.example.transporte.vehicular.api_transporte.ms_transporte.controllers;

import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes.DashboardResumenDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes.DashboardAnaliticoDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.services.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/dashboard/cache/refresh")
    public ResponseEntity<Void> refrescarCacheDashboard() {
        reporteService.invalidarCacheDashboard();
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResumenDto> obtenerDatosDashboard() {
        return ResponseEntity.ok(reporteService.obtenerResumenDashboard());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/dashboard/analitico")
    public ResponseEntity<DashboardAnaliticoDto> obtenerDashboardAnalitico() {
        return ResponseEntity.ok(reporteService.obtenerDashboardAnalitico());
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/vehiculos")
    public ResponseEntity<byte[]> exportarVehiculosExcel() {
        return construirRespuestaExcel(reporteService.generarExcelVehiculos(), "Reporte_Vehiculos.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/conductores")
    public ResponseEntity<byte[]> exportarConductoresExcel() {
        return construirRespuestaExcel(reporteService.generarExcelConductores(), "Reporte_Conductores.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/empadronamientos")
    public ResponseEntity<byte[]> exportarEmpadronamientosExcel() {
        return construirRespuestaExcel(reporteService.generarExcelEmpadronamientos(), "Reporte_Empadronamientos.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/personas")
    public ResponseEntity<byte[]> exportarPersonasExcel() {
        return construirRespuestaExcel(reporteService.generarExcelPersonas(), "Reporte_Personas.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/asociaciones")
    public ResponseEntity<byte[]> exportarAsociacionesExcel() {
        return construirRespuestaExcel(reporteService.generarExcelAsociaciones(), "Reporte_Asociaciones.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/aseguradoras")
    public ResponseEntity<byte[]> exportarAseguradorasExcel() {
        return construirRespuestaExcel(reporteService.generarExcelAseguradoras(), "Reporte_Aseguradoras.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/tucs")
    public ResponseEntity<byte[]> exportarTucsExcel() {
        return construirRespuestaExcel(reporteService.generarExcelTucs(), "Reporte_TUCs.xlsx");
    }

    @PreAuthorize("hasAnyRole('superadministrador', 'administrador')")
    @GetMapping("/excel/vehiculos-seguros")
    public ResponseEntity<byte[]> exportarVehiculosSegurosExcel() {
        return construirRespuestaExcel(reporteService.generarExcelVehiculosSeguros(), "Reporte_Vehiculos_Seguros.xlsx");
    }

    private ResponseEntity<byte[]> construirRespuestaExcel(byte[] contenido, String nombreArchivo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", nombreArchivo);
        return new ResponseEntity<>(contenido, headers, HttpStatus.OK);
    }
}