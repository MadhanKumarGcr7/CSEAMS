package com.cseams.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResultDTO {

    @NotNull(message = "Participation ID is required")
    private Long participationId;

    @NotBlank(message = "Attendance status is required")
    private String attendanceStatus;

    @NotBlank(message = "Result position is required")
    private String resultPosition;

    @NotBlank(message = "Event level is required")
    private String eventLevel;
}
