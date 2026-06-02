package com.cseams.controller;

import com.cseams.dto.EventDTO;
import com.cseams.model.Event;
import com.cseams.model.Student;
import com.cseams.model.User;
import com.cseams.repository.StudentRepository;
import com.cseams.repository.UserRepository;
import com.cseams.service.EventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/events")
public class EventController {

    @Autowired
    private EventService eventService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping
    public ResponseEntity<List<EventDTO>> getAllEvents() {
        List<EventDTO> list = eventService.getAllEvents().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
        Event event = eventService.getEventById(id);
        return ResponseEntity.ok(convertToDTO(event));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Staff')")
    public ResponseEntity<?> createEvent(@Valid @RequestBody EventDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User creator = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            Event event = eventService.createEvent(dto, creator);
            return ResponseEntity.ok(convertToDTO(event));
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Staff')")
    public ResponseEntity<?> updateEvent(@PathVariable Long id, @Valid @RequestBody EventDTO dto) {
        try {
            Event event = eventService.updateEvent(id, dto);
            return ResponseEntity.ok(convertToDTO(event));
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Staff')")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        try {
            eventService.deleteEvent(id);
            Map<String, String> msg = new HashMap<>();
            msg.put("message", "Event deleted successfully");
            return ResponseEntity.ok(msg);
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    @PostMapping("/{id}/register")
    @PreAuthorize("hasRole('Student')")
    public ResponseEntity<?> registerStudent(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            Student student = studentRepository.findByUser_UserId(user.getUserId())
                    .orElseThrow(() -> new RuntimeException("Student profile not found"));
            
            eventService.registerStudentForEvent(id, student);
            Map<String, String> msg = new HashMap<>();
            msg.put("message", "Registered successfully. Pending approval by coordinator.");
            return ResponseEntity.ok(msg);
        } catch (Exception e) {
            Map<String, String> err = new HashMap<>();
            err.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(err);
        }
    }

    private EventDTO convertToDTO(Event event) {
        return EventDTO.builder()
                .eventId(event.getEventId())
                .eventName(event.getEventName())
                .category(event.getCategory().name())
                .description(event.getDescription())
                .eventDate(event.getEventDate())
                .venue(event.getVenue())
                .organiser(event.getOrganiser())
                .regDeadline(event.getRegDeadline())
                .maxParticipants(event.getMaxParticipants())
                .status(event.getStatus().name())
                .departmentId(event.getDepartment() != null ? event.getDepartment().getDeptId() : null)
                .coordinatorIds(event.getCoordinators().stream().map(com.cseams.model.Staff::getStaffId).collect(Collectors.toSet()))
                .build();
    }
}
