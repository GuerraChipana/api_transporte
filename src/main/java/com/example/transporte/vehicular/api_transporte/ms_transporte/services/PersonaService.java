package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
// IMPORTS DE TUS NUEVOS DTOS ORGANIZADOS
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.BuscarPersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.CambioEstadoPersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.PersonaRepository;
import com.example.transporte.vehicular.api_transporte.usuarios.models.entity.Usuario;
import com.example.transporte.vehicular.api_transporte.usuarios.Repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PersonaService {

    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final StorageService storageService;
    private final RestTemplate restTemplate;

    @Value("${reniec.api.url}")
    private String reniecUrl;

    @Value("${reniec.ruc}")
    private String reniecRuc;

    // --- 1. CONSULTAR RENIEC ---
    public Map<String, Object> consultarPersona(BuscarPersonaDto dto, Long idUserAuth) {

        // Obtenemos dni del usuario que consulta (para auditoría de la API Reniec)
        Usuario usuarioAuth = usuarioRepository.findById(idUserAuth)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        String url = String.format("%s?nuDniConsulta=%s&nuDniUsuario=%s&nuRucUsuario=%s&password=%s&out=json",
                reniecUrl, dto.getDni(), usuarioAuth.getDni(), reniecRuc, dto.getPassword_consulta());

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            JsonNode datos = root.path("consultarResponse").path("return").path("datosPersona");

            if (datos.isMissingNode()) {
                throw new NegocioException("No se encontraron datos en RENIEC para el DNI: " + dto.getDni());
            }

            Map<String, Object> resultado = new HashMap<>();
            resultado.put("dni", dto.getDni());
            resultado.put("nombre", datos.path("prenombres").asText());
            resultado.put("apPaterno", datos.path("apPrimer").asText());
            resultado.put("apMaterno", datos.path("apSegundo").asText());
            resultado.put("direccion", datos.path("direccion").asText());
            resultado.put("ubigeo", datos.path("ubigeo").asText());
            resultado.put("foto", datos.path("foto").asText()); // Base64

            return resultado;

        } catch (Exception e) {
            if (e instanceof NegocioException)
                throw (NegocioException) e;
            throw new NegocioException("Error en comunicación con RENIEC: " + e.getMessage());
        }
    }

    // --- 2. CREAR PERSONA ---
    @Transactional
    public Persona crearPersona(PersonaDto dto) {

        if (personaRepository.existsByDni(dto.getDni())) {
            throw new NegocioException("Ya existe una persona con el DNI " + dto.getDni());
        }
        if (dto.getCorreo() != null && !dto.getCorreo().isEmpty()
                && personaRepository.existsByCorreo(dto.getCorreo())) {
            throw new NegocioException("El correo ya está registrado.");
        }

        Persona persona = new Persona();
        persona.setDni(dto.getDni());
        persona.setNombre(dto.getNombre());
        persona.setAp_paterno(dto.getApPaterno());
        persona.setAp_materno(dto.getApMaterno());
        persona.setTelefono(dto.getTelefono());
        persona.setUbigeo(dto.getUbigeo());
        persona.setCorreo(dto.getCorreo());
        persona.setDomicilio(dto.getDomicilio());

        // Manejo de IMAGEN (Base64 -> FTP)
        if (dto.getFotoBase64() != null && !dto.getFotoBase64().isEmpty()) {
            try {
                // Subimos al FTP y obtenemos la URL pública
                String urlFoto = storageService.subirBase64(dto.getFotoBase64(), "img_pers", dto.getDni());
                persona.setFoto(urlFoto);
            } catch (Exception e) {
                throw new NegocioException("Error al guardar la foto en FTP: " + e.getMessage());
            }
        }

        return personaRepository.save(persona);
    }

    // --- 3. ACTUALIZAR PERSONA (PATCH - Solo actualiza lo que envías) ---
    @Transactional
    public Persona actualizarPersona(Long id, PersonaDto dto) {
        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada con ID: " + id));

        // 1. DNI (Validar duplicado solo si se envía y es diferente al actual)
        if (dto.getDni() != null && !dto.getDni().isEmpty()) {
            if (!dto.getDni().equals(persona.getDni()) && personaRepository.existsByDni(dto.getDni())) {
                throw new NegocioException("El DNI ya está registrado por otra persona.");
            }
            persona.setDni(dto.getDni());
        }

        // 2. Nombre
        if (dto.getNombre() != null && !dto.getNombre().isEmpty()) {
            persona.setNombre(dto.getNombre());
        }

        // 3. Apellido Paterno
        if (dto.getApPaterno() != null && !dto.getApPaterno().isEmpty()) {
            persona.setAp_paterno(dto.getApPaterno());
        }

        // 4. Apellido Materno
        if (dto.getApMaterno() != null) { // Puede querer borrarlo enviando cadena vacía, así que solo validamos null
            persona.setAp_materno(dto.getApMaterno());
        }

        // 5. Teléfono
        if (dto.getTelefono() != null) {
            persona.setTelefono(dto.getTelefono());
        }

        // 6. Ubigeo
        if (dto.getUbigeo() != null) {
            persona.setUbigeo(dto.getUbigeo());
        }

        // 7. Domicilio
        if (dto.getDomicilio() != null) {
            persona.setDomicilio(dto.getDomicilio());
        }

        // 8. Correo (Validar duplicado solo si se envía y es diferente)
        if (dto.getCorreo() != null && !dto.getCorreo().isEmpty()) {
            // Solo validamos si el correo es diferente al que ya tiene
            if (!dto.getCorreo().equals(persona.getCorreo())) {
                if (personaRepository.existsByCorreo(dto.getCorreo())) {
                    throw new NegocioException("El correo ya está en uso por otra persona.");
                }
            }
            persona.setCorreo(dto.getCorreo());
        }

        // 9. Foto (Ya lo tenías bien, es opcional)
        if (dto.getFotoBase64() != null && !dto.getFotoBase64().isEmpty()) {
            try {
                String urlFoto = storageService.subirBase64(dto.getFotoBase64(), "img_pers", persona.getDni());
                persona.setFoto(urlFoto);
            } catch (Exception e) {
                throw new NegocioException("Error al actualizar la foto en FTP: " + e.getMessage());
            }
        }

        return personaRepository.save(persona);
    }

    // --- 4. LISTAR ---
    public List<Persona> listarPersonas() {
        return personaRepository.findAll();
    }

    // --- 4. Buscar por ID ---
    public Persona obtenerPersonaPorId(Long id) {
        return personaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada con ID: " + id));
    }

    // --- 5. CAMBIAR ESTADO ---
    @Transactional
    public Persona cambiarEstado(Long id, CambioEstadoPersonaDto dto) {
        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada"));

        persona.setEstado(dto.getEstado());

        if (dto.getEstado() == 0) {
            persona.setDetalle_baja(dto.getDetalle_baja());
        } else {
            persona.setDetalle_baja(null);
        }

        return personaRepository.save(persona);
    }
}