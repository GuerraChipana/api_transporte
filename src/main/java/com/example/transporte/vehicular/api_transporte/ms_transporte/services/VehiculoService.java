package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.PersonaRepository;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final PersonaRepository personaRepository;
    private final StorageService storageService;

    // --- MÉTODO PRIVADO PARA VALIDACIONES ---
    private void validarDuplicados(VehiculoDto dto, Vehiculo vehiculoActual) {

        if (dto.getPlaca() != null &&
                (vehiculoActual == null || !dto.getPlaca().equals(vehiculoActual.getPlaca())) &&
                vehiculoRepository.existsByPlaca(dto.getPlaca())) {

            throw new NegocioException("La placa " + dto.getPlaca() + " ya existe.");
        }

        if (dto.getNTarjeta() != null &&
                (vehiculoActual == null || !dto.getNTarjeta().equals(vehiculoActual.getNTarjeta())) &&
                vehiculoRepository.existsBynTarjeta(dto.getNTarjeta())) {

            throw new NegocioException("La tarjeta " + dto.getNTarjeta() + " ya existe.");
        }

        if (dto.getNMotor() != null &&
                (vehiculoActual == null || !dto.getNMotor().equals(vehiculoActual.getNMotor())) &&
                vehiculoRepository.existsBynMotor(dto.getNMotor())) {

            throw new NegocioException("El motor " + dto.getNMotor() + " ya existe.");
        }
    }

    // --- CREAR VEHÍCULO ---
    @Transactional
    public VehiculoResponseDto crearVehiculo(VehiculoDto dto, MultipartFile imagen) {

        // 1. Validaciones de Duplicados (Placa, Motor, Tarjeta)
        validarDuplicados(dto, null);

        // 2. Validaciones de Propietarios
        if (dto.getPropietario1Id() == null) {
            throw new NegocioException("El propietario 1 es obligatorio.");
        }
        if (dto.getPropietario2Id() != null && dto.getPropietario1Id().equals(dto.getPropietario2Id())) {
            throw new NegocioException("Los propietarios no pueden ser la misma persona.");
        }

        // Buscar Propietario 1
        Persona prop1 = personaRepository.findById(dto.getPropietario1Id())
                .orElseThrow(() -> new RecursoNoEncontradoException("El propietario 1 no existe."));

        if (prop1.getEstado() == 0) {
            throw new NegocioException("El propietario 1 (" + prop1.getNombre() + ") no se encuentra activo.");
        }

        // Buscar Propietario 2 (si existe)
        Persona prop2 = null;
        if (dto.getPropietario2Id() != null) {
            prop2 = personaRepository.findById(dto.getPropietario2Id())
                    .orElseThrow(() -> new RecursoNoEncontradoException("El propietario 2 no existe."));

            if (prop2.getEstado() == 0) {
                throw new NegocioException("El propietario 2 (" + prop2.getNombre() + ") no se encuentra activo.");
            }
        }

        // 3. Crear la entidad
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setPlaca(dto.getPlaca());
        vehiculo.setNTarjeta(dto.getNTarjeta());
        vehiculo.setNMotor(dto.getNMotor());
        vehiculo.setMarca(dto.getMarca());
        vehiculo.setColor(dto.getColor());
        vehiculo.setAno_de_compra(Year.of(dto.getAno_de_compra()));

        vehiculo.setPropietario1(prop1);
        vehiculo.setPropietario2(prop2); // Puede ser null, y está bien

        // 4. Subir Imagen FTP (Si viene en el request)
        if (imagen != null && !imagen.isEmpty()) {
            try {
                // Nombre: vehiculo_ABC-123.jpg
                String nombreArchivo = "vehiculo_" + dto.getPlaca();

                // Usamos el servicio que ya creaste (subirArchivo normal, NO base64)
                String urlImagen = storageService.subirArchivo(imagen, "img_vehiculo", nombreArchivo);

                vehiculo.setImagen_url(urlImagen);
            } catch (Exception e) {
                throw new NegocioException("Error al subir la imagen del vehículo: " + e.getMessage());
            }
        }

        // 5. Guardar en BD
        Vehiculo vehiculoGuardado = vehiculoRepository.save(vehiculo);

        return VehiculoResponseDto.fromEntity(vehiculoGuardado);
    }

    // --- 2. LISTAR TODOS LOS VEHÍCULOS (CON PAGINACIÓN) ---
    @Transactional(readOnly = true)
    public Page<VehiculoResponseDto> listarVehiculos(int pagina, int tamano) {
        // Usamos findAllOptimizado que carga propietarios con JOIN FETCH (evita N+1)
        return vehiculoRepository.findAllOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "idVehi"))
        ).map(VehiculoResponseDto::fromEntity);
    }

    // Método legacy para compatibilidad (sin paginación)
    @Transactional(readOnly = true)
    public List<VehiculoResponseDto> listarVehiculos() {
        // Para compatibilidad, retorna máximo 100 registros
        return vehiculoRepository.findAllOptimizado(
                PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "idVehi"))
        ).getContent().stream()
                .map(VehiculoResponseDto::fromEntity)
                .toList();
    }

    // --- LISTAR SOLO ACTIVOS (CON PAGINACIÓN) ---
    @Transactional(readOnly = true)
    public Page<VehiculoResponseDto> listarActivosConPaginacion(int pagina, int tamano) {
        return vehiculoRepository.findAllActivosOptimizado(
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "idVehi"))
        ).map(VehiculoResponseDto::fromEntity);
    }

    // --- BUSCAR POR TÉRMINO ---
    @Transactional(readOnly = true)
    public Page<VehiculoResponseDto> buscarVehiculos(String termino, int pagina, int tamano) {
        return vehiculoRepository.buscarPorTermino(
                termino,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "idVehi"))
        ).map(VehiculoResponseDto::fromEntity);
    }

    // --- LISTAR POR ESTADO ---
    @Transactional(readOnly = true)
    public Page<VehiculoResponseDto> listarPorEstado(Integer estado, int pagina, int tamano) {
        return vehiculoRepository.findByEstadoOptimizado(
                estado,
                PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "idVehi"))
        ).map(VehiculoResponseDto::fromEntity);
    }

    // --- 3. OBTENER VEHÍCULO POR ID ---
    @Transactional(readOnly = true)
    public VehiculoResponseDto obtenerPorId(Long id) {
        return vehiculoRepository.findByIdOptimizado(id)
                .map(VehiculoResponseDto::fromEntity)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado con ID: " + id));
    }

    // --- 4. ACTUALIZAR VEHÍCULO ---
    @Transactional
    public VehiculoResponseDto actualizarVehiculo(Long id, VehiculoDto dto, MultipartFile nuevaImagen) {

        // 1. Buscar Vehículo existente
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado con ID: " + id));

        String placaAntigua = vehiculo.getPlaca();
        String placaNueva = (dto.getPlaca() != null && !dto.getPlaca().isEmpty()) ? dto.getPlaca() : placaAntigua;

        // 2. Validaciones de Duplicados (Excluyendo al propio vehículo)
        validarDuplicados(dto, vehiculo);

        // 3. Actualizar Datos Básicos (Patch: solo si no son null)
        if (dto.getPlaca() != null)
            vehiculo.setPlaca(dto.getPlaca());
        if (dto.getNTarjeta() != null)
            vehiculo.setNTarjeta(dto.getNTarjeta());
        if (dto.getNMotor() != null)
            vehiculo.setNMotor(dto.getNMotor());
        if (dto.getMarca() != null)
            vehiculo.setMarca(dto.getMarca());
        if (dto.getColor() != null)
            vehiculo.setColor(dto.getColor());
        if (dto.getAno_de_compra() != null)
            vehiculo.setAno_de_compra(Year.of(dto.getAno_de_compra()));

        // 4. Actualizar Propietarios
        actualizarPropietarios(vehiculo, dto);

        // --- LÓGICA DE IMAGEN INTELIGENTE ---

        // CASO A: Cambió la placa (y tiene imagen previa) -> RENOMBRAR en FTP
        if (!placaAntigua.equals(placaNueva) && vehiculo.getImagen_url() != null) {
            try {
                // Extraemos el nombre viejo desde la URL: "vehiculo_ABC-123.jpg"
                String nombreViejoConExt = storageService.obtenerNombreDesdeUrl(vehiculo.getImagen_url());

                // Extraemos la extensión (.jpg, .png)
                String extension = "";
                if (nombreViejoConExt != null && nombreViejoConExt.contains(".")) {
                    extension = nombreViejoConExt.substring(nombreViejoConExt.lastIndexOf("."));
                }

                // Armamos el nuevo nombre: "vehiculo_XYZ-999.jpg"
                String nombreNuevoConExt = "vehiculo_" + placaNueva + extension;

                // Llamamos al FTP para renombrar
                String nuevaUrl = storageService.renombrarArchivo("img_vehiculo", nombreViejoConExt, nombreNuevoConExt);

                // Actualizamos BD
                vehiculo.setImagen_url(nuevaUrl);

            } catch (Exception e) {
                // Logueamos error pero no detenemos la transacción (opcional)
                System.err.println("Advertencia: No se pudo renombrar la imagen en FTP: " + e.getMessage());
            }
        }

        // CASO B: Subieron una NUEVA imagen -> SOBRESCRIBIR en FTP
        if (nuevaImagen != null && !nuevaImagen.isEmpty()) {
            try {
                // Usamos la placa actual (sea nueva o vieja) para el nombre
                String nombreArchivo = "vehiculo_" + vehiculo.getPlaca();

                // Al subir con el mismo nombre, el FTP reemplaza el archivo anterior
                String urlImagen = storageService.subirArchivo(nuevaImagen, "img_vehiculo", nombreArchivo);

                vehiculo.setImagen_url(urlImagen);
            } catch (Exception e) {
                throw new NegocioException("Error al actualizar la imagen del vehículo: " + e.getMessage());
            }
        }

        Vehiculo actualizado = vehiculoRepository.save(vehiculo);
        return VehiculoResponseDto.fromEntity(actualizado);
    }

    // --- MÉTODOS AUXILIARES ---

    private void actualizarPropietarios(Vehiculo vehiculo, VehiculoDto dto) {

        // --- PROPIETARIO 1 ---
        if (dto.getPropietario1Id() != null) {
            Persona p1 = personaRepository.findById(dto.getPropietario1Id())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Propietario 1 no encontrado"));
            vehiculo.setPropietario1(p1);
        }

        // --- PROPIETARIO 2 ---
        if (dto.getPropietario2Id() != null) {
            // Si mandan un ID válido -> lo actualizamos
            Persona p2 = personaRepository.findById(dto.getPropietario2Id())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Propietario 2 no encontrado"));
            vehiculo.setPropietario2(p2);

        } else {
            // 🔥 SI NO MANDAN NADA → LO ELIMINAMOS
            vehiculo.setPropietario2(null);
        }

        // Validación final
        if (vehiculo.getPropietario2() != null &&
                vehiculo.getPropietario1().getIdPers()
                        .equals(vehiculo.getPropietario2().getIdPers())) {

            throw new NegocioException("Los propietarios no pueden ser la misma persona.");
        }
    }

    @Transactional
    public VehiculoResponseDto cambiarEstado(Long id, DTOCambioEstado dto) {

        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado"));

        // Si pasa de ACTIVO (1) a INACTIVO (0), exigir detalle de baja
        if (vehiculo.getEstado() == 1 && dto.getEstado() == 0 &&
                (dto.getDetalle_baja() == null || dto.getDetalle_baja().isBlank())) {

            throw new IllegalArgumentException(
                    "El detalle de baja es obligatorio al desactivar el vehículo");
        }
        vehiculo.setEstado(dto.getEstado());
        // Limpiar detalle si se activa
        vehiculo.setDetalle_baja(dto.getEstado() == 0 ? dto.getDetalle_baja() : null);

        return VehiculoResponseDto.fromEntity(vehiculoRepository.save(vehiculo));
    }
}