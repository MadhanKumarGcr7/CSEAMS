package com.cseams.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AchievementTypeConverter implements AttributeConverter<Achievement.AchievementType, String> {

    @Override
    public String convertToDatabaseColumn(Achievement.AchievementType attribute) {
        if (attribute == null) return null;
        if (attribute == Achievement.AchievementType.Runner_Up) return "Runner-Up";
        if (attribute == java.lang.Enum.valueOf(Achievement.AchievementType.class, "Special_Award") || attribute == Achievement.AchievementType.Special_Award) return "Special Award";
        return attribute.name();
    }

    @Override
    public Achievement.AchievementType convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        if ("Runner-Up".equals(dbData)) return Achievement.AchievementType.Runner_Up;
        if ("Special Award".equals(dbData)) return Achievement.AchievementType.Special_Award;
        return Achievement.AchievementType.valueOf(dbData);
    }
}
