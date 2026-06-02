package com.cseams.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Ranking entity - Maintains the current leaderboard position for each student.
 * One-to-one with Student; updated after every points transaction.
 */
@Entity
@Table(name = "ranking")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ranking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ranking_id")
    private Long rankingId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    @Builder.Default
    @Column(name = "total_points", nullable = false)
    private int totalPoints = 0;

    @Builder.Default
    @Column(name = "events_count", nullable = false)
    private int eventsCount = 0;

    @Column(name = "overall_rank")
    private Integer overallRank;

    @Column(name = "dept_rank")
    private Integer deptRank;

    @Column(name = "year_rank")
    private Integer yearRank;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    public void preUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }
}
