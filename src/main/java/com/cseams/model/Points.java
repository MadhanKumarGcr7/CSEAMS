package com.cseams.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Points entity - Records a points transaction for a student's participation.
 * One-to-one relationship with Participation.
 */
@Entity
@Table(name = "points")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Points {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "point_id")
    private Long pointId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "participation_id", nullable = false, unique = true)
    private Participation participation;

    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded;

    @Column(name = "transaction_date", updatable = false)
    private LocalDateTime transactionDate;

    @Column(length = 255)
    private String description;

    @PrePersist
    public void prePersist() {
        this.transactionDate = LocalDateTime.now();
    }
}
