package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.vehiculo.VehiculoDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Vehiculo;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.VehiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final StorageService storageService;

    // CASO 1: Actualizar datos normales y/o cambiar la foto (Misma placa)
    @Transactional
    public Vehiculo actualizarVehiculo(Integer id, VehiculoDto dto, MultipartFile nuevaImagen) {

        // 1. Buscamos el vehículo
        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado con ID: " + id));

        // 2. Actualizamos datos básicos (Color, Motor, Marca, etc.)
        // OJO: No permitimos cambiar la PLACA aquí para evitar desincronización con la
        // foto
        vehiculo.setColor(dto.getColor());
        vehiculo.setMarca(dto.getMarca());
        vehiculo.setNMotor(dto.getNMotor()); // Antes: setN_motor
        vehiculo.setNTarjeta(dto.getNTarjeta()); // Antes: setN_tarjeta
        vehiculo.setAno_de_compra(java.time.Year.of(dto.getAno_de_compra()));
        // ... mapear el resto de campos o usar un Mapper ...

        // 3. Lógica de la Imagen (Reemplazo)
        if (nuevaImagen != null && !nuevaImagen.isEmpty()) {
            // Usamos la placa ACTUAL como nombre.
            // Al usar 'subirArchivo' con el mismo nombre, el FTP sobrescribe el archivo
            // viejo.
            String nombreArchivo = "vehiculo_" + vehiculo.getPlaca();

            // Esto sube la foto nueva, chancando a la anterior
            String url = storageService.subirArchivo(nuevaImagen, "img_vehi", nombreArchivo);

            // Guardamos la URL (por si acaso cambió la extensión .jpg a .png)
            vehiculo.setImagen_url(url);
        }

        return vehiculoRepository.save(vehiculo);
    }

    // CASO 2: Corrección de Placa (Renombrado de archivo)
    @Transactional
    public Vehiculo corregirPlaca(Integer id, String nuevaPlaca) {

        Vehiculo vehiculo = vehiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado"));

        // String placaVieja = vehiculo.getPlaca();
        String urlVieja = vehiculo.getImagen_url(); // ej: .../img_vehi/vehiculo_ABC.jpg

        // Validación extra: Verificar que la nueva placa no exista ya en la BD
        if (vehiculoRepository.existsByPlaca(nuevaPlaca)) {
            throw new RuntimeException("La placa " + nuevaPlaca + " ya está registrada en otro vehículo.");
        }

        // 1. Actualizamos el dato en BD
        vehiculo.setPlaca(nuevaPlaca);

        // 2. Renombramos la imagen en el FTP si existe
        if (urlVieja != null && !urlVieja.isEmpty()) {

            // Extraemos el nombre viejo desde la URL
            String nombreViejo = storageService.obtenerNombreDesdeUrl(urlVieja); // vehiculo_ABC.jpg

            if (nombreViejo != null && nombreViejo.contains(".")) {
                // Obtenemos la extensión (.jpg, .png)
                String extension = nombreViejo.substring(nombreViejo.lastIndexOf("."));

                // Creamos el nuevo nombre: vehiculo_NUEVAPLACA.jpg
                String nombreNuevo = "vehiculo_" + nuevaPlaca + extension;

                try {
                    // El servicio FTP renombra el archivo físico
                    String nuevaUrl = storageService.renombrarArchivo("img_vehi", nombreViejo, nombreNuevo);

                    // Actualizamos la URL en la base de datos
                    vehiculo.setImagen_url(nuevaUrl);

                } catch (Exception e) {
                    // Logueamos el error pero NO detenemos la transacción.
                    // A veces es preferible que se cambie la placa en BD aunque la foto se quede
                    // con nombre viejo.
                    // O puedes lanzar excepción si quieres que sea estricto.
                    System.err.println("ADVERTENCIA: Se cambió la placa pero falló el renombrado de imagen FTP: "
                            + e.getMessage());
                }
            }
        }

        return vehiculoRepository.save(vehiculo);
    }
}