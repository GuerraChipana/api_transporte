package com.example.transporte.vehicular.api_transporte.ms_transporte.services;

import com.example.transporte.vehicular.api_transporte.config.exception.custom.NegocioException;
import com.example.transporte.vehicular.api_transporte.config.exception.custom.RecursoNoEncontradoException;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.DTOCambioEstado;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.BuscarPersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.persona.PersonaResponseDto;
import com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity.Persona;
import com.example.transporte.vehicular.api_transporte.ms_transporte.repository.PersonaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class PersonaService {

    private static final Logger log = LoggerFactory.getLogger(PersonaService.class);

    private final PersonaRepository personaRepository;
    private final StorageService storageService;
    private final RestTemplate restTemplate;

    @Value("${reniec.api.url}")
    private String reniecUrl;

    @Value("${reniec.ruc}")
    private String reniecRuc;

    @Value("${reniec.dniUser}")
    private String dniUser;

    // --- 1. CONSULTAR RENIEC ---
    public Map<String, Object> consultarPersona(BuscarPersonaDto dto, Long idUserAuth) {

        String url = String.format("%s?nuDniConsulta=%s&nuDniUsuario=%s&nuRucUsuario=%s&password=%s&out=json",
                reniecUrl, dto.getDni(), dniUser, reniecRuc, dto.getPassword_consulta());

        try {
            // 1. Configuramos los Headers para saltar la pantalla de Ngrok
            HttpHeaders headers = new HttpHeaders();
            headers.set("ngrok-skip-browser-warning", "true");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // 2. Usamos exchange en lugar de getForEntity para poder enviar el Header
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            // LOG TEMPORAL: Esto te ayudará a ver en consola qué responde Node.js/Ngrok
            // realmente
            log.debug("Respuesta cruda del proxy RENIEC: {}", response.getBody());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());
            JsonNode datos = root.path("consultarResponse").path("return").path("datosPersona");

            // 3. Validamos si el nodo existe
            if (datos.isMissingNode()) {
                // Obtenemos el mensaje de error de RENIEC si es que lo enviaron
                String deResultado = root.path("consultarResponse").path("return").path("deResultado")
                        .asText("Sin detalles");
                throw new NegocioException(
                        "No se encontraron datos en RENIEC para el DNI: " + dto.getDni() + ". Detalle: " + deResultado);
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

        } catch (NegocioException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error en comunicacion con RENIEC (Proxy): {}", e.getMessage(), e);
            throw new NegocioException("Error en comunicacion con RENIEC. Verifique la conexion.");
        }
    }

    // --- 2. CREAR PERSONA ---
    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public PersonaResponseDto crearPersona(PersonaDto dto) {
        if (personaRepository.existsByDni(dto.getDni())) {
            throw new NegocioException("Ya existe una persona con el DNI " + dto.getDni());
        }
        if (dto.getCorreo() != null && !dto.getCorreo().trim().isEmpty()
                && personaRepository.existsByCorreo(dto.getCorreo().trim())) {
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

        if (dto.getFotoBase64() != null && !dto.getFotoBase64().isEmpty()) {
            try {
                String urlFoto = storageService.subirBase64(dto.getFotoBase64(), "img_pers", dto.getDni());
                persona.setFoto(urlFoto);
            } catch (Exception e) {
                throw new NegocioException("Error al guardar la foto en FTP: " + e.getMessage());
            }
        }

        Persona personaGuardada = personaRepository.save(persona);
        return PersonaResponseDto.fromEntity(personaGuardada);
    }

    // --- 3. ACTUALIZAR PERSONA ---
    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public PersonaResponseDto actualizarPersona(Long id, PersonaDto dto) {
        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada con ID: " + id));

        // Validaciones y seteos (se mantienen igual a tu código)
        if (dto.getDni() != null && !dto.getDni().isEmpty()) {
            if (!dto.getDni().equals(persona.getDni()) && personaRepository.existsByDni(dto.getDni())) {
                throw new NegocioException("El DNI ya está registrado por otra persona.");
            }
            persona.setDni(dto.getDni());
        }

        if (dto.getNombre() != null && !dto.getNombre().isEmpty())
            persona.setNombre(dto.getNombre());
        if (dto.getApPaterno() != null && !dto.getApPaterno().isEmpty())
            persona.setAp_paterno(dto.getApPaterno());
        if (dto.getApMaterno() != null)
            persona.setAp_materno(dto.getApMaterno());
        if (dto.getTelefono() != null)
            persona.setTelefono(dto.getTelefono());
        if (dto.getUbigeo() != null)
            persona.setUbigeo(dto.getUbigeo());
        if (dto.getDomicilio() != null)
            persona.setDomicilio(dto.getDomicilio());

        if (dto.getCorreo() != null && !dto.getCorreo().isEmpty()) {
            if (!dto.getCorreo().equals(persona.getCorreo()) && personaRepository.existsByCorreo(dto.getCorreo())) {
                throw new NegocioException("El correo ya está en uso por otra persona.");
            }
            persona.setCorreo(dto.getCorreo());
        }

        if (dto.getFotoBase64() != null && !dto.getFotoBase64().isEmpty()) {
            try {
                String urlFoto = storageService.subirBase64(dto.getFotoBase64(), "img_pers", persona.getDni());
                persona.setFoto(urlFoto);
            } catch (Exception e) {
                throw new NegocioException("Error al actualizar la foto en FTP: " + e.getMessage());
            }
        }

        Persona personaActualizada = personaRepository.save(persona);
        return PersonaResponseDto.fromEntity(personaActualizada);
    }

    // --- 4. LISTAR PERSONAS ---
    @Transactional(readOnly = true)
    public List<PersonaResponseDto> listarPersonas() {
        return personaRepository.findAll().stream()
                .map(PersonaResponseDto::fromEntity) // Convertimos cada Entidad a DTO
                .collect(Collectors.toList());
    }

    // --- 5. BUSCAR POR ID ---
    @Transactional(readOnly = true)
    public PersonaResponseDto obtenerPersonaPorId(Long id) {
        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada con ID: " + id));
        return PersonaResponseDto.fromEntity(persona);
    }

    // --- 6. CAMBIAR ESTADO ---
    @Transactional
    @CacheEvict(cacheNames = {"dashboardResumen", "dashboardAnalitico"}, allEntries = true)
    public PersonaResponseDto cambiarEstado(Long id, DTOCambioEstado dto) {
        Persona persona = personaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Persona no encontrada"));

        persona.setEstado(dto.getEstado());

        if (dto.getEstado() == 0) {
            persona.setDetalle_baja(dto.getDetalle_baja());
        } else {
            persona.setDetalle_baja(null);
        }

        Persona personaActualizada = personaRepository.save(persona);
        return PersonaResponseDto.fromEntity(personaActualizada);
    }
}
