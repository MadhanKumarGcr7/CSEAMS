package com.cseams.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Student entity linked to a User account.
 */
@Entity
@Table(name = "student")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "roll_number", nullable = false, unique = true, length = 20)
    private String rollNumber;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "year_of_study", nullable = false)
    private int yearOfStudy;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(length = 15)
    private String mobile;

    @Column(name = "profile_photo", length = 255)
    private String profilePhoto;
}
