package com.cseams.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AttendanceStatusConverter implements AttributeConverter<Participation.AttendanceStatus, String> {

    @Override
    public String convertToDatabaseColumn(Participation.AttendanceStatus attribute) {
        if (attribute == null) return null;
        if (attribute == Participation.AttendanceStatus.Not_Marked) return "Not Marked";
        return attribute.name();
    }

    @Override
    public Participation.AttendanceStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        if ("Not Marked".equals(dbData)) return Participation.AttendanceStatus.Not_Marked;
        return Participation.AttendanceStatus.valueOf(dbData);
    }
}
