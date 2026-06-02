package com.cseams.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PointsConfigDTO {
    
    private Long configId;

    @NotBlank(message = "Level is required")
    private String level;

    @NotBlank(message = "Position is required")
    private String position;

    @NotNull(message = "Points value is required")
    @Min(value = 0, message = "Points value cannot be negative")
    private int pointsValue;
}
