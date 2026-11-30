package com.example.transporte.vehicular.api_transporte.config.response;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice(basePackages = "com.example.transporte.vehicular.api_transporte")
@RequiredArgsConstructor
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {

    // ObjectMapper inyectado como bean singleton en lugar de instanciarse por
    // request
    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request, ServerHttpResponse response) {

        // 1. Si ya es de tipo ApiResponse (como los Errores que acabamos de hacer), no
        // lo tocamos
        if (body instanceof ApiResponse) {
            return body;
        }

        // Si el cuerpo es un archivo (arreglo de bytes), lo dejamos pasar tal cual
        if (body instanceof byte[]) {
            return body;
        }

        // Manejo especial de Strings: Spring usa StringHttpMessageConverter
        if (body instanceof String) {
            try {
                return objectMapper.writeValueAsString(new ApiResponse<Object>(true, body));
            } catch (JsonProcessingException e) {
                return body;
            }
        }

        // 4. Para todo lo demás (Tus Listas, tu Login, tus DTOs), lo envuelve como
        // ÉXITO
        return new ApiResponse<Object>(true, body);
    }
}
