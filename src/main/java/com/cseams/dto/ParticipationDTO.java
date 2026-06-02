package com.cseams.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ParticipationDTO {
    private Long participationId;
    
    private Long eventId;
    private String eventName;
    private String eventCategory;
    private String eventDate;
    private String eventLevel;
    
    private Long studentId;
    private String studentName;
    private String studentRollNumber;
    private String studentDeptCode;
    
    private LocalDateTime regDate;
    private String approvalStatus;
    private String attendanceStatus;
    private String resultPosition;
}
