package com.example.transporte.vehicular.api_transporte.config.response;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@RestControllerAdvice(basePackages = "com.example.transporte.vehicular.api_transporte")
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true; // Interceptamos todo y lo filtramos adentro
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request, ServerHttpResponse response) {

        // 1. Si ya es de tipo ApiResponse (como los Errores que acabamos de hacer), no lo tocamos
        if (body instanceof ApiResponse) {
            return body;
        }

        // --- LA SOLUCIÓN AQUÍ ---
        // 2. Si el cuerpo de la respuesta es un archivo (arreglo de bytes), lo dejamos pasar tal cual
        // Esto evita el error "cannot be cast to class [B" al exportar los reportes
        if (body instanceof byte[]) {
            return body;
        }
        // ------------------------

        // 3. Manejo especial de Strings de Spring
        if (body instanceof String) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.writeValueAsString(new ApiResponse<>(true, body));
            } catch (JsonProcessingException e) {
                return body;
            }
        }

        // 4. Para todo lo demás (Tus Listas, tu Login, tus DTOs), lo envuelve como ÉXITO
        return new ApiResponse<>(true, body);
    }
}