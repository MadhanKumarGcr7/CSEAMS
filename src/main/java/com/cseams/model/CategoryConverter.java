package com.cseams.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CategoryConverter implements AttributeConverter<Event.Category, String> {

    @Override
    public String convertToDatabaseColumn(Event.Category category) {
        if (category == null) {
            return null;
        }
        if (category == Event.Category.Club_Activity) {
            return "Club Activity";
        }
        return category.name();
    }

    @Override
    public Event.Category convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        if ("Club Activity".equals(dbData)) {
            return Event.Category.Club_Activity;
        }
        try {
            return Event.Category.valueOf(dbData);
        } catch (IllegalArgumentException e) {
            // Check if there is any database value with underscores
            if ("Club_Activity".equals(dbData)) {
                return Event.Category.Club_Activity;
            }
            throw e;
        }
    }
}
