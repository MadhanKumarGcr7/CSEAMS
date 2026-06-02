package com.cseams.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Participation entity - Records a student's registration for an event.
 */
@Entity
@Table(name = "participation",
       uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "student_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Participation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "participation_id")
    private Long participationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "reg_date", updatable = false)
    private LocalDateTime regDate;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 10)
    private ApprovalStatus approvalStatus = ApprovalStatus.Pending;

    @Builder.Default
    @Column(name = "attendance_status", nullable = false, length = 15)
    private AttendanceStatus attendanceStatus = AttendanceStatus.Not_Marked;

    @Builder.Default
    @Column(name = "result_position", nullable = false, length = 15)
    private ResultPosition resultPosition = ResultPosition.N_A;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "event_level", nullable = false, length = 15)
    private EventLevel eventLevel = EventLevel.College;

    @PrePersist
    public void prePersist() {
        this.regDate = LocalDateTime.now();
    }

    public enum ApprovalStatus {
        Pending, Approved, Rejected
    }

    public enum AttendanceStatus {
        Present, Absent, Not_Marked
    }

    public enum ResultPosition {
        Winner, Runner_Up, Participant, N_A
    }

    public enum EventLevel {
        College, Intercollege, National
    }
}
