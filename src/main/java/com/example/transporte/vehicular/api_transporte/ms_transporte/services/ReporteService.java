package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.alibaba.excel.EasyExcel;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.aseguradora.DtoAseguradaResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.asociaciones.DtoAsociacionResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.conductor.DtoConductorResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.empadronamiento.DtoEmpadronamientoResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.reportes.*;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.tuc.DtoTucResponse;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    // 1. Inyectamos los repositorios que ya existen
    private final VehiculoRepository vehiculoRepository;
    private final ConductorRepository conductorRepository;
    private final AsociacionRepository asociacionRepository;
    private final TucRepository tucRepository;
    private final PersonaRepository personaRepository;
    private final EmpadronamientoRepository empadronamientoRepository;
    private final AseguradoraRepository aseguradoraRepository;

    // --- A. MÉTODO PARA EL DASHBOARD EN REACT ---
    public DashboardResumenDto obtenerResumenDashboard() {
        // para evaluar el estado, asumimos que 1 segun estado activo
        return DashboardResumenDto.builder()
                .totalVehiculosActiv(vehiculoRepository.countByEstado(1))
                .totalConductoresActiv(conductorRepository.countByEstado(1))
                .totalAsociacionesActiv(asociacionRepository.countByEstado(1))
                .totalTucsActiv(tucRepository.countByEstado(1))
                .totalPersonasActiv(personaRepository.countByEstado(1))
                .totalAseguradorasActiv(aseguradoraRepository.countByEstado(1))
                .totalEmpadronamientosActiv(empadronamientoRepository.countByEstado(1))
                .build();
    }

    // --- MÉTODO PARA EXPORTAR VEHÍCULOS A EXCEL ---
    public byte[] generarExcelVehiculos() {
        // 1. Buscamos en BD, pasamos a tu ResponseDto, y luego al DTO del Excel
        List<VehiculoExcelDto> listaExportar = vehiculoRepository.findAll().stream()
                .map(VehiculoResponseDto::fromEntity) // 1° Pasa a tu DTO complejo (con anidados)
                .map(VehiculoExcelDto::fromResponseDto) // 2° Pasa al DTO plano (listo para Excel)
                .collect(Collectors.toList());

        // 2. Usamos EasyExcel para generar el archivo
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        EasyExcel.write(out, VehiculoExcelDto.class)
                .sheet("Vehículos Registrados") // Nombre de la hoja en el Excel
                .doWrite(listaExportar); // EasyExcel dibuja la cabecera y llena los datos automáticamente

        return out.toByteArray();
    }

    // --- MÉTODO PARA EXPORTAR CONDUCTORES A EXCEL ---
    public byte[] generarExcelConductores() {
        // Similar al método de vehículos, pero adaptado a conductores
        // 1. Buscamos en BD, pasamos a tu ResponseDto, y luego al DTO del Excel
        List<ConductorExcelDto> listaExportar = conductorRepository.findAll().stream()
                .map(DtoConductorResponse::fromEntity) // Pasa a tu DTO complejo
                .map(ConductorExcelDto::fromResponseDto) // Pasa al DTO plano para Excel
                .collect(Collectors.toList());

        // 2. Usamos EasyExcel para generar el archivo
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        EasyExcel.write(out, ConductorExcelDto.class)
                .sheet("Conductores Registrados") // Nombre de la hoja en el Excel
                .doWrite(listaExportar); // EasyExcel dibuja la cabecera y llena los datos automáticamente

        return out.toByteArray();
    }

    // --- MÉTODO PARA EXPORTAR EMPADRONAMIENTOS A EXCEL ---
    public byte[] generarExcelEmpadronamientos() {
        List<EmpadronamientoExcelDto> listaExportar = empadronamientoRepository.findAll().stream()
                .map(DtoEmpadronamientoResponse::fromEntity) // Pasa a tu DTO complejo
                .map(EmpadronamientoExcelDto::fromResponseDto) // Pasa a tu DTO plano para Excel
                .collect(Collectors.toList());

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        EasyExcel.write(out, EmpadronamientoExcelDto.class)
                .sheet("Empadronamientos Registrados") // Nombre de la hoja en el Excel
                .doWrite(listaExportar); // EasyExcel dibuja la cabecera y llena los datos automáticamente

        return out.toByteArray();
    }

    // --- MÉTODO PARA EXPORTAR PERSONAS A EXCEL ---
    public byte[] generarExcelPersonas() {
        List<PersonaExcelDto> listaExportar = personaRepository.findAll().stream()
                .map(PersonaResponseDto::fromEntity) // Pasa a tu DTO complejo
                .map(PersonaExcelDto::fromResponseDto) // Pasa a tu DTO plano para Excel
                .collect(Collectors.toList());

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        EasyExcel.write(out, PersonaExcelDto.class)
                .sheet("Personas Registradas") // Nombre de la hoja en el Excel
                .doWrite(listaExportar); // EasyExcel dibuja la cabecera y llena los datos automáticamente

        return out.toByteArray();
    }

    // --- MÉTODO PARA EXPORTAR ASOCIACIONES A EXCEL ---
    public byte[] generarExcelAsociaciones() {
        List<AsociacionExcelDto> listaExportar = asociacionRepository.findAll().stream()
                .map(DtoAsociacionResponse::fromEntity) // Pasa a tu DTO complejo
                .map(AsociacionExcelDto::fromResponseDto) // Pasa al DTO plano para Excel
                .collect(Collectors.toList());

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        EasyExcel.write(out, AsociacionExcelDto.class)
                .sheet("Asociaciones Registradas") // Nombre de la hoja en el Excel
                .doWrite(listaExportar); // EasyExcel dibuja la cabecera y llena los datos automáticamente

        return out.toByteArray();
    }

    // --- MÉTODO PARA EXPORTAR ASEGURADORAS A EXCEL ---
    public byte[] generarExcelAseguradoras() {
        List<AseguradoraExcelDto> listaExportar = aseguradoraRepository.findAll().stream()
                .map(DtoAseguradaResponse::fromEntity) // Pasa a tu DTO complejo
                .map(AseguradoraExcelDto::fromResponseDto) // Pasa al DTO plano para Excel
                .collect(Collectors.toList());

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        EasyExcel.write(out, AseguradoraExcelDto.class)
                .sheet("Aseguradoras Registradas") // Nombre de la hoja en el Excel
                .doWrite(listaExportar); // EasyExcel dibuja la cabecera y llena los datos automáticamente

        return out.toByteArray();
    }

    // --- MÉTODO PARA EXPORTAR TUCS A EXCEL ---
    public byte[] generarExcelTucs() {
        List<TucExcelDto> listaExportar = tucRepository.findAll().stream()
                .map(DtoTucResponse::fromEntity) // Pasa a tu DTO complejo
                .map(TucExcelDto::fromResponseDto) // Pasa al DTO plano para Excel
                .collect(Collectors.toList());

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        EasyExcel.write(out, TucExcelDto.class)
                .sheet("TUCs Registrados") // Nombre de la hoja en el Excel
                .doWrite(listaExportar); // EasyExcel dibuja la cabecera y llena los datos automáticamente

        return out.toByteArray();
    }

}