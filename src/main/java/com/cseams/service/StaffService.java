package com.cseams.service;

import com.cseams.dto.ResultDTO;
import com.cseams.model.*;
import com.cseams.repository.AchievementRepository;
import com.cseams.repository.EventRepository;
import com.cseams.repository.ParticipationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StaffService {

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private AuditService auditService;

    public Participation approveParticipation(Long participationId, User staffUser) {
        Participation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new RuntimeException("Participation record not found"));

        participation.setApprovalStatus(Participation.ApprovalStatus.Approved);
        participation = participationRepository.save(participation);

        auditService.logWithUser(staffUser, "Approve Participation", "Participation", participationId,
                "Approved registration of " + participation.getStudent().getFullName() + " for event: " + participation.getEvent().getEventName());

        // Notify student
        notificationService.createNotification(
                "Registration Approved",
                "Your registration for the event '" + participation.getEvent().getEventName() + "' has been approved.",
                Notification.TargetRole.Student,
                null,
                staffUser
        );

        return participation;
    }

    public Participation rejectParticipation(Long participationId, User staffUser) {
        Participation participation = participationRepository.findById(participationId)
                .orElseThrow(() -> new RuntimeException("Participation record not found"));

        participation.setApprovalStatus(Participation.ApprovalStatus.Rejected);
        participation = participationRepository.save(participation);

        auditService.logWithUser(staffUser, "Reject Participation", "Participation", participationId,
                "Rejected registration of " + participation.getStudent().getFullName() + " for event: " + participation.getEvent().getEventName());

        // Notify student
        notificationService.createNotification(
                "Registration Rejected",
                "Your registration for the event '" + participation.getEvent().getEventName() + "' was rejected.",
                Notification.TargetRole.Student,
                null,
                staffUser
        );

        return participation;
    }

    public void submitResults(Long eventId, List<ResultDTO> results, User staffUser) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        for (ResultDTO result : results) {
            Participation participation = participationRepository.findById(result.getParticipationId())
                    .orElseThrow(() -> new RuntimeException("Participation record not found: " + result.getParticipationId()));

            if (!participation.getEvent().getEventId().equals(eventId)) {
                throw new RuntimeException("Participation record does not belong to the specified event");
            }

            participation.setAttendanceStatus(Participation.AttendanceStatus.valueOf(result.getAttendanceStatus()));
            participation.setResultPosition(Participation.ResultPosition.valueOf(result.getResultPosition()));
            participation.setEventLevel(Participation.EventLevel.valueOf(result.getEventLevel()));

            participationRepository.save(participation);

            // Award/Update points
            pointsService.awardPoints(participation);

            // Synchronize Achievements
            syncAchievements(participation);
        }

        // Complete the event
        event.setStatus(Event.EventStatus.Completed);
        eventRepository.save(event);

        auditService.logWithUser(staffUser, "Submit Results", "Event", eventId, "Submitted results for event: " + event.getEventName());

        // Notify all student participants that results are out
        notificationService.createNotification(
                "Results Declared: " + event.getEventName(),
                "Results and attendance for the event '" + event.getEventName() + "' have been declared. Check your profile for points!",
                Notification.TargetRole.Student,
                null,
                staffUser
        );
    }

    @Autowired
    private com.cseams.repository.StudentRepository studentRepository;

    public void addDirectResult(Long eventId, String rollNumber, String eventLevel, String resultPosition, User staffUser) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        Student student = studentRepository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new RuntimeException("Student not found with roll number: " + rollNumber));

        Optional<Participation> existingPart = participationRepository.findByEvent_EventIdAndStudent_StudentId(eventId, student.getStudentId());
        
        Participation participation;
        if (existingPart.isPresent()) {
            participation = existingPart.get();
        } else {
            participation = Participation.builder()
                    .event(event)
                    .student(student)
                    .approvalStatus(Participation.ApprovalStatus.Approved)
                    .build();
        }

        participation.setAttendanceStatus(Participation.AttendanceStatus.Present);
        participation.setEventLevel(Participation.EventLevel.valueOf(eventLevel));
        participation.setResultPosition(Participation.ResultPosition.valueOf(resultPosition));

        participation = participationRepository.save(participation);

        // Award points and sync achievements
        pointsService.awardPoints(participation);
        syncAchievements(participation);

        auditService.logWithUser(staffUser, "Add Direct Result", "Event", eventId, "Directly added result for " + rollNumber + " in event: " + event.getEventName());
    }

    private void syncAchievements(Participation participation) {
        Student student = participation.getStudent();
        Event event = participation.getEvent();
        Participation.ResultPosition pos = participation.getResultPosition();

        Optional<Achievement> existingAchievement = achievementRepository
                .findByStudent_StudentIdAndEvent_EventId(student.getStudentId(), event.getEventId());

        if (participation.getAttendanceStatus() == Participation.AttendanceStatus.Present && 
            (pos == Participation.ResultPosition.Winner || pos == Participation.ResultPosition.Runner_Up)) {
            
            Achievement.AchievementType type = pos == Participation.ResultPosition.Winner 
                    ? Achievement.AchievementType.Winner 
                    : Achievement.AchievementType.Runner_Up;

            Achievement achievement;
            if (existingAchievement.isPresent()) {
                achievement = existingAchievement.get();
                achievement.setAchievementType(type);
                achievement.setDescription(type + " - " + participation.getEventLevel() + " Level at " + event.getEventName());
            } else {
                achievement = Achievement.builder()
                        .student(student)
                        .event(event)
                        .achievementType(type)
                        .description(type + " - " + participation.getEventLevel() + " Level at " + event.getEventName())
                        .awardedDate(event.getEventDate())
                        .build();
            }
            achievementRepository.save(achievement);
        } else {
            // Remove achievement if the status was changed or updated to not winning
            existingAchievement.ifPresent(achievement -> achievementRepository.delete(achievement));
        }
    }
}
