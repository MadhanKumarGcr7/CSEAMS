package com.cseams.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ResultPositionConverter implements AttributeConverter<Participation.ResultPosition, String> {

    @Override
    public String convertToDatabaseColumn(Participation.ResultPosition attribute) {
        if (attribute == null) return null;
        if (attribute == Participation.ResultPosition.Runner_Up) return "Runner-Up";
        if (attribute == Participation.ResultPosition.N_A) return "N/A";
        return attribute.name();
    }

    @Override
    public Participation.ResultPosition convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        if ("Runner-Up".equals(dbData)) return Participation.ResultPosition.Runner_Up;
        if ("N/A".equals(dbData)) return Participation.ResultPosition.N_A;
        return Participation.ResultPosition.valueOf(dbData);
    }
}
