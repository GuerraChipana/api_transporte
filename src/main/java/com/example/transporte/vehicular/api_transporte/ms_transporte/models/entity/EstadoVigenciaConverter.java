package com.example.transporte.vehicular.api_transporte.ms_transporte.models.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// autoApply = true hace que se aplique solo, sin anotaciones extra en la entidad
@Converter(autoApply = true)
public class EstadoVigenciaConverter implements AttributeConverter<EstadoVigencia, String> {

    @Override
    public String convertToDatabaseColumn(EstadoVigencia attribute) {
        if (attribute == null) {
            return null;
        }
        // De Java a MySQL: Retorna "No Vencido"
        return attribute.getDbValue();
    }

    @Override
    public EstadoVigencia convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        // De MySQL a Java: Convierte "No Vencido" a EstadoVigencia.NO_VENCIDO
        return EstadoVigencia.fromDbValue(dbData);
    }
}