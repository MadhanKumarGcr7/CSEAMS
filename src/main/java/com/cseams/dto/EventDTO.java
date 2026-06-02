package com.cseams.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.util.Set;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EventDTO {
    
    private Long eventId;

    @NotBlank(message = "Event name is required")
    @Size(max = 150, message = "Event name must not exceed 150 characters")
    private String eventName;

    @NotBlank(message = "Category is required")
    private String category; // Maps to Event.Category

    private String description;

    @NotNull(message = "Event date is required")
    private LocalDate eventDate;

    @NotBlank(message = "Venue is required")
    @Size(max = 200, message = "Venue name must not exceed 200 characters")
    private String venue;

    @NotBlank(message = "Organiser is required")
    @Size(max = 100, message = "Organiser name must not exceed 100 characters")
    private String organiser;

    @NotNull(message = "Registration deadline is required")
    private LocalDate regDeadline;

    @Min(value = 0, message = "Max participants must be zero (unlimited) or positive")
    private int maxParticipants;

    private String status; // Maps to Event.EventStatus

    private Long departmentId; // Associated department (optional)

    private Set<Long> coordinatorIds; // Assigned staff coordinators
}
