package com.cseams.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Department entity.
 */
@Entity
@Table(name = "department")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dept_id")
    private Long deptId;

    @Column(name = "dept_name", nullable = false, length = 100)
    private String deptName;

    @Column(name = "dept_code", nullable = false, unique = true, length = 20)
    private String deptCode;

    @Column(name = "hod_name", length = 100)
    private String hodName;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;
}
