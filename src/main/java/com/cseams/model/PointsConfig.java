package com.cseams.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * PointsConfig entity - Configurable points scheme per level and position.
 * Manages the points allocation table (FR-047, FR-013).
 */
@Entity
@Table(name = "points_config",
       uniqueConstraints = @UniqueConstraint(columnNames = {"level", "position"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PointsConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "config_id")
    private Long configId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private Level level;

    @Column(nullable = false, length = 15)
    private Position position;

    @Column(name = "points_value", nullable = false)
    private int pointsValue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum Level {
        College, Intercollege, National
    }

    public enum Position {
        Winner, Runner_Up, Participant
    }
}
