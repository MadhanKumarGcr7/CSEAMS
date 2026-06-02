package com.cseams.service;

import com.cseams.dto.EventDTO;
import com.cseams.model.*;
import com.cseams.repository.DepartmentRepository;
import com.cseams.repository.EventRepository;
import com.cseams.repository.ParticipationRepository;
import com.cseams.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private AuditService auditService;

    public Event createEvent(EventDTO dto, User creator) {
        if (dto.getRegDeadline().isAfter(dto.getEventDate())) {
            throw new RuntimeException("Registration deadline cannot be after the event date.");
        }

        Department department = null;
        if (dto.getDepartmentId() != null) {
            department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
        }

        Set<Staff> coordinators = new HashSet<>();
        if (dto.getCoordinatorIds() != null) {
            for (Long staffId : dto.getCoordinatorIds()) {
                Staff staff = staffRepository.findById(staffId)
                        .orElseThrow(() -> new RuntimeException("Staff coordinator not found: " + staffId));
                coordinators.add(staff);
            }
        }

        Event.Category category = Event.Category.valueOf(dto.getCategory());
        
        Event event = Event.builder()
                .eventName(dto.getEventName())
                .category(category)
                .description(dto.getDescription())
                .eventDate(dto.getEventDate())
                .venue(dto.getVenue())
                .organiser(dto.getOrganiser())
                .regDeadline(dto.getRegDeadline())
                .maxParticipants(dto.getMaxParticipants())
                .status(Event.EventStatus.Upcoming)
                .department(department)
                .coordinators(coordinators)
                .createdBy(creator)
                .build();

        event = eventRepository.save(event);

        auditService.logWithUser(creator, "Create Event", "Event", event.getEventId(), "Created event: " + event.getEventName());

        // Broadcast notification to all students (or department specific students)
        String message = String.format("A new event '%s' has been scheduled on %s at %s. Registrations are open until %s!",
                event.getEventName(), event.getEventDate(), event.getVenue(), event.getRegDeadline());
        
        notificationService.createNotification(
                "New Event: " + event.getEventName(), 
                message, 
                Notification.TargetRole.Student, 
                department, 
                creator
        );

        return event;
    }

    public Event updateEvent(Long eventId, EventDTO dto) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (dto.getRegDeadline().isAfter(dto.getEventDate())) {
            throw new RuntimeException("Registration deadline cannot be after the event date.");
        }

        Department department = null;
        if (dto.getDepartmentId() != null) {
            department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
        }

        Set<Staff> coordinators = new HashSet<>();
        if (dto.getCoordinatorIds() != null) {
            for (Long staffId : dto.getCoordinatorIds()) {
                Staff staff = staffRepository.findById(staffId)
                        .orElseThrow(() -> new RuntimeException("Staff coordinator not found: " + staffId));
                coordinators.add(staff);
            }
        }

        event.setEventName(dto.getEventName());
        event.setCategory(Event.Category.valueOf(dto.getCategory()));
        event.setDescription(dto.getDescription());
        event.setEventDate(dto.getEventDate());
        event.setVenue(dto.getVenue());
        event.setOrganiser(dto.getOrganiser());
        event.setRegDeadline(dto.getRegDeadline());
        event.setMaxParticipants(dto.getMaxParticipants());
        event.setDepartment(department);
        event.setCoordinators(coordinators);

        if (dto.getStatus() != null) {
            event.setStatus(Event.EventStatus.valueOf(dto.getStatus()));
        }

        event = eventRepository.save(event);
        auditService.log("Update Event", "Event", event.getEventId(), "Updated event details for: " + event.getEventName());
        return event;
    }

    public void deleteEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        eventRepository.delete(event);
        auditService.log("Delete Event", "Event", eventId, "Deleted event: " + event.getEventName());
    }

    public Event getEventById(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getEventsByStatus(Event.EventStatus status) {
        return eventRepository.findByStatus(status);
    }

    public List<Event> getEventsByCategory(Event.Category category) {
        return eventRepository.findByCategory(category);
    }

    public List<Event> getEventsByCoordinator(Long staffId) {
        return eventRepository.findByCoordinatorStaffId(staffId);
    }

    public List<Event> getEventsByCoordinatorAndStatus(Long staffId, Event.EventStatus status) {
        return eventRepository.findByCoordinatorAndStatus(staffId, status);
    }

    /**
     * Cron scheduled method running every midnight to auto-update event status.
     * Updates:
     * - Upcoming -> Ongoing: if event_date is today.
     * - Ongoing -> Completed: if event_date is before today.
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void updateEventStatuses() {
        LocalDate today = LocalDate.now();
        
        List<Event> upcomingToOngoing = eventRepository.findEventsToMarkOngoing(today);
        for (Event event : upcomingToOngoing) {
            event.setStatus(Event.EventStatus.Ongoing);
            eventRepository.save(event);
            auditService.log("Auto Status Change", "Event", event.getEventId(), "Event marked as ONGOING automatically.");
        }

        List<Event> ongoingToCompleted = eventRepository.findEventsToMarkCompleted(today);
        for (Event event : ongoingToCompleted) {
            event.setStatus(Event.EventStatus.Completed);
            eventRepository.save(event);
            auditService.log("Auto Status Change", "Event", event.getEventId(), "Event marked as COMPLETED automatically.");
        }
    }

    // --- Student Registration ---
    public Participation registerStudentForEvent(Long eventId, Student student) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getStatus() != Event.EventStatus.Upcoming) {
            throw new RuntimeException("Registration is only open for upcoming events.");
        }

        if (LocalDate.now().isAfter(event.getRegDeadline())) {
            throw new RuntimeException("Registration deadline has passed.");
        }

        if (participationRepository.existsByEvent_EventIdAndStudent_StudentId(eventId, student.getStudentId())) {
            throw new RuntimeException("You are already registered for this event.");
        }

        // Capacity check
        if (event.getMaxParticipants() > 0) {
            long approvedCount = participationRepository.countApprovedByEvent(eventId);
            if (approvedCount >= event.getMaxParticipants()) {
                throw new RuntimeException("Event capacity limit reached.");
            }
        }

        Participation participation = Participation.builder()
                .event(event)
                .student(student)
                .approvalStatus(Participation.ApprovalStatus.Pending)
                .attendanceStatus(Participation.AttendanceStatus.Not_Marked)
                .resultPosition(Participation.ResultPosition.N_A)
                .eventLevel(Participation.EventLevel.College) // Default level
                .build();

        participation = participationRepository.save(participation);
        auditService.log("Student Register", "Event", eventId, 
                "Student " + student.getFullName() + " registered for event: " + event.getEventName());

        return participation;
    }
}
