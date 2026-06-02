package com.cseams.controller;

import com.cseams.dto.ResultDTO;
import com.cseams.model.*;
import com.cseams.repository.EventRepository;
import com.cseams.repository.ParticipationRepository;
import com.cseams.repository.UserRepository;
import com.cseams.repository.StaffRepository;
import com.cseams.service.StaffService;
import com.cseams.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasRole('Staff')")
public class StaffController {

    @Autowired
    private StaffService staffService;

    @Autowired
    private EventService eventService;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private com.cseams.service.RankingService rankingService;

    // --- Page Routes ---
    @GetMapping("/staff/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Staff staff = staffRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Staff profile not found"));

        // Get events coordinated by this staff
        model.addAttribute("events", eventService.getEventsByCoordinator(staff.getStaffId()));
        model.addAttribute("staff", staff);
        return "staff/dashboard";
    }

    @GetMapping("/staff/students")
    public String studentsDirectory(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Staff staff = staffRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Staff profile not found"));

        // Fetch students alongside their points and sort them by Roll Number
        java.util.List<Ranking> rankings = new java.util.ArrayList<>(rankingService.getOverallLeaderboard());
        rankings.sort((r1, r2) -> r1.getStudent().getRollNumber().compareToIgnoreCase(r2.getStudent().getRollNumber()));
        model.addAttribute("rankings", rankings);
        model.addAttribute("staff", staff);
        return "staff/students";
    }

    @GetMapping("/staff/event-manage/{eventId}")
    public String manageEvent(@PathVariable Long eventId, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Staff staff = staffRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Staff profile not found"));

        Event event = eventService.getEventById(eventId);
        
        // Ensure this staff coordinates this event
        boolean coordinates = event.getCoordinators().stream()
                .anyMatch(c -> c.getStaffId().equals(staff.getStaffId()));
        if (!coordinates) {
            throw new RuntimeException("Access denied: You are not a coordinator for this event.");
        }

        List<Participation> participations = participationRepository.findByEvent_EventId(eventId);

        model.addAttribute("event", event);
        model.addAttribute("participations", participations);
        model.addAttribute("staff", staff);
        return "staff/event-manage";
    }

    @GetMapping("/staff/reports")
    public String reportsPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Staff staff = staffRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Staff profile not found"));

        model.addAttribute("events", eventService.getEventsByCoordinator(staff.getStaffId()));
        model.addAttribute("staff", staff);
        return "staff/reports";
    }

    // --- REST APIs ---
    @PostMapping("/api/staff/participation/{id}/approve")
    @ResponseBody
    public ResponseEntity<?> approveParticipation(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User staffUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            Participation p = staffService.approveParticipation(id, staffUser);
            return ResponseEntity.ok(Map.of("message", "Registration request approved successfully", "status", p.getApprovalStatus().name()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/api/staff/participation/{id}/reject")
    @ResponseBody
    public ResponseEntity<?> rejectParticipation(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User staffUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            Participation p = staffService.rejectParticipation(id, staffUser);
            return ResponseEntity.ok(Map.of("message", "Registration request rejected successfully", "status", p.getApprovalStatus().name()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/api/staff/events/{id}/results")
    @ResponseBody
    public ResponseEntity<?> submitResults(@PathVariable Long id, @RequestBody List<ResultDTO> results, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User staffUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            staffService.submitResults(id, results, staffUser);
            return ResponseEntity.ok(Map.of("message", "Event attendance and results updated successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/api/staff/events/{id}/add-direct-result")
    @ResponseBody
    public ResponseEntity<?> addDirectResult(@PathVariable Long id, @RequestBody Map<String, String> payload, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User staffUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            
            String rollNumber = payload.get("rollNumber");
            String eventLevel = payload.get("eventLevel");
            String resultPosition = payload.get("resultPosition");
            
            if (rollNumber == null || rollNumber.trim().isEmpty()) {
                throw new RuntimeException("Roll number is required.");
            }

            staffService.addDirectResult(id, rollNumber.trim(), eventLevel, resultPosition, staffUser);
            return ResponseEntity.ok(Map.of("message", "Direct result added successfully for student " + rollNumber));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
