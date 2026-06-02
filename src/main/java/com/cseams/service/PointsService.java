package com.cseams.service;

import com.cseams.model.Participation;
import com.cseams.model.Points;
import com.cseams.model.PointsConfig;
import com.cseams.repository.PointsConfigRepository;
import com.cseams.repository.PointsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PointsService {

    @Autowired
    private PointsRepository pointsRepository;

    @Autowired
    private PointsConfigRepository pointsConfigRepository;

    @Autowired
    private RankingService rankingService;

    @Autowired
    private AuditService auditService;

    public void awardPoints(Participation participation) {
        if (participation == null) {
            return;
        }

        // Only award points if participation is approved, student is present, and has a valid result
        if (participation.getApprovalStatus() != Participation.ApprovalStatus.Approved ||
            participation.getAttendanceStatus() != Participation.AttendanceStatus.Present ||
            participation.getResultPosition() == Participation.ResultPosition.N_A) {
            
            // If points were previously awarded, remove them
            removePoints(participation);
            return;
        }

        // Map EventLevel to PointsConfig.Level
        PointsConfig.Level level = PointsConfig.Level.valueOf(participation.getEventLevel().name());
        
        // Map ResultPosition to PointsConfig.Position
        PointsConfig.Position position;
        try {
            position = PointsConfig.Position.valueOf(participation.getResultPosition().name());
        } catch (IllegalArgumentException e) {
            removePoints(participation);
            return;
        }

        // Retrieve points configuration
        Optional<PointsConfig> configOpt = pointsConfigRepository.findByLevelAndPosition(level, position);
        int pointsAwarded = 0;
        if (configOpt.isPresent()) {
            pointsAwarded = configOpt.get().getPointsValue();
        } else {
            // Hardcoded defaults as safety fallback
            if (level == PointsConfig.Level.National) {
                pointsAwarded = position == PointsConfig.Position.Winner ? 100 : (position == PointsConfig.Position.Runner_Up ? 90 : 75);
            } else if (level == PointsConfig.Level.Intercollege) {
                pointsAwarded = position == PointsConfig.Position.Winner ? 50 : (position == PointsConfig.Position.Runner_Up ? 30 : 20);
            } else {
                pointsAwarded = position == PointsConfig.Position.Winner ? 30 : (position == PointsConfig.Position.Runner_Up ? 20 : 10);
            }
        }

        Optional<Points> existingPoints = pointsRepository.findByParticipation_ParticipationId(participation.getParticipationId());
        Points points;
        if (existingPoints.isPresent()) {
            points = existingPoints.get();
            points.setPointsAwarded(pointsAwarded);
            points.setDescription(position + " at " + level + " level - " + participation.getEvent().getEventName());
        } else {
            points = Points.builder()
                    .student(participation.getStudent())
                    .event(participation.getEvent())
                    .participation(participation)
                    .pointsAwarded(pointsAwarded)
                    .description(position + " at " + level + " level - " + participation.getEvent().getEventName())
                    .build();
        }

        pointsRepository.save(points);
        auditService.log("Awarded Points", "Student", participation.getStudent().getStudentId(), 
                "Awarded " + pointsAwarded + " points to " + participation.getStudent().getFullName() + " for event: " + participation.getEvent().getEventName());

        // Recalculate rankings
        rankingService.recalculateRankings();
    }

    public void removePoints(Participation participation) {
        Optional<Points> existingPoints = pointsRepository.findByParticipation_ParticipationId(participation.getParticipationId());
        if (existingPoints.isPresent()) {
            pointsRepository.delete(existingPoints.get());
            auditService.log("Removed Points", "Student", participation.getStudent().getStudentId(), 
                    "Removed points for event: " + participation.getEvent().getEventName());
            
            // Recalculate rankings
            rankingService.recalculateRankings();
        }
    }

    public List<Points> getPointsByStudent(Long studentId) {
        return pointsRepository.findByStudent_StudentId(studentId);
    }
}
