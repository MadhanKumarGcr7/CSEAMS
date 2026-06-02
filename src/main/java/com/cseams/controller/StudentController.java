package com.cseams.controller;

import com.cseams.model.*;
import com.cseams.repository.AchievementRepository;
import com.cseams.repository.ParticipationRepository;
import com.cseams.repository.RankingRepository;
import com.cseams.repository.StudentRepository;
import com.cseams.repository.UserRepository;
import com.cseams.service.CertificateService;
import com.cseams.service.EventService;
import com.cseams.service.NotificationService;
import com.cseams.service.RankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@PreAuthorize("hasRole('Student')")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventService eventService;

    @Autowired
    private RankingService rankingService;

    @Autowired
    private RankingRepository rankingRepository;

    @Autowired
    private ParticipationRepository participationRepository;

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private NotificationService notificationService;

    // --- Page Routes ---
    @GetMapping("/student/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Student student = studentRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        Ranking ranking = rankingRepository.findByStudent_StudentId(student.getStudentId())
                .orElseGet(() -> Ranking.builder().student(student).totalPoints(0).eventsCount(0).build());

        model.addAttribute("student", student);
        model.addAttribute("ranking", ranking);
        
        // Fetch 5 recent notifications
        List<Notification> notifications = notificationService.getNotificationsForUser(user).stream()
                .limit(5).collect(Collectors.toList());
        model.addAttribute("notifications", notifications);

        return "student/dashboard";
    }

    @GetMapping("/student/events")
    public String eventsPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Student student = studentRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        List<Event> upcomingEvents = eventService.getEventsByStatus(Event.EventStatus.Upcoming);
        
        // Find events student has already registered for
        List<Participation> participations = participationRepository.findByStudent_StudentId(student.getStudentId());
        List<Long> registeredEventIds = participations.stream()
                .map(p -> p.getEvent().getEventId())
                .collect(Collectors.toList());

        model.addAttribute("events", upcomingEvents);
        model.addAttribute("registeredEventIds", registeredEventIds);
        model.addAttribute("student", student);
        return "student/events";
    }

    @GetMapping("/student/history")
    public String historyPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Student student = studentRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        List<Participation> participations = participationRepository.findByStudent_StudentId(student.getStudentId());
        
        model.addAttribute("participations", participations);
        model.addAttribute("student", student);
        return "student/history";
    }

    @GetMapping("/student/rankings")
    public String rankingsPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Student student = studentRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        model.addAttribute("overallLeaderboard", rankingService.getOverallLeaderboard());
        if (student.getDepartment() != null) {
            model.addAttribute("deptLeaderboard", rankingService.getDeptLeaderboard(student.getDepartment().getDeptId()));
        }
        model.addAttribute("yearLeaderboard", rankingService.getYearLeaderboard(student.getYearOfStudy()));
        model.addAttribute("student", student);
        return "student/rankings";
    }

    @GetMapping("/student/certificates")
    public String certificatesPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Student student = studentRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        List<Achievement> achievements = achievementRepository.findByStudent_StudentId(student.getStudentId());

        model.addAttribute("achievements", achievements);
        model.addAttribute("student", student);
        return "student/certificates";
    }

    @GetMapping("/student/notifications")
    public String notificationsPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        Student student = studentRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Student profile not found"));

        model.addAttribute("notifications", notificationService.getNotificationsForUser(user));
        model.addAttribute("student", student);
        return "student/notifications";
    }

    // --- REST APIs ---
    @PostMapping("/api/student/certificate/{achievementId}/generate")
    @ResponseBody
    public ResponseEntity<?> generateCertificate(@PathVariable Long achievementId, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            Student student = studentRepository.findByUser_UserId(user.getUserId())
                    .orElseThrow(() -> new RuntimeException("Student profile not found"));

            Achievement achievement = achievementRepository.findById(achievementId)
                    .orElseThrow(() -> new RuntimeException("Achievement not found"));

            if (!achievement.getStudent().getStudentId().equals(student.getStudentId())) {
                return ResponseEntity.status(403).body(Map.of("message", "Access Denied: This achievement does not belong to you."));
            }

            String certPath = certificateService.generateCertificate(achievementId);
            return ResponseEntity.ok(Map.of("url", certPath));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
