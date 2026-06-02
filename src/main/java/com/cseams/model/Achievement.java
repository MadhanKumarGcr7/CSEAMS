package com.cseams.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

/**
 * Achievement entity - Records student awards and certificates earned from events.
 */
@Entity
@Table(name = "achievement")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "achievement_id")
    private Long achievementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(name = "achievement_type", nullable = false, length = 20)
    private AchievementType achievementType;

    @Column(length = 255)
    private String description;

    @Column(name = "awarded_date", nullable = false)
    private LocalDate awardedDate;

    @Column(name = "certificate_path", length = 500)
    private String certificatePath;

    public enum AchievementType {
        Winner, Runner_Up, Participation, Special_Award
    }
}
