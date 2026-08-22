package com.example.transporte.vehicular.api_transporte.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.springframework.boot.jackson.JsonComponent;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;

@JsonComponent
public class StringSanitizationDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value == null) {
            return null;
        }
        
        // 1. Limpieza de espacios en blanco al inicio/final (Trimming)
        String trimmed = value.trim();
        
        // 2. Escape HTML nativo de Spring para neutralizar ataques XSS
        return HtmlUtils.htmlEscape(trimmed);
    }
}