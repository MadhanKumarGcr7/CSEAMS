package com.cseams.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PointsConfigPositionConverter implements AttributeConverter<PointsConfig.Position, String> {

    @Override
    public String convertToDatabaseColumn(PointsConfig.Position attribute) {
        if (attribute == null) return null;
        if (attribute == PointsConfig.Position.Runner_Up) return "Runner-Up";
        return attribute.name();
    }

    @Override
    public PointsConfig.Position convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        if ("Runner-Up".equals(dbData)) return PointsConfig.Position.Runner_Up;
        return PointsConfig.Position.valueOf(dbData);
    }
}
