package com.cseams.dto;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportFilterDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private String category;
    private Long deptId;
    private Integer yearOfStudy;
    private String level;
    private String format; // "pdf" or "csv"
}
