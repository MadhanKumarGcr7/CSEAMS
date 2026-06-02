package com.cseams.controller;

import com.cseams.dto.PointsConfigDTO;
import com.cseams.dto.ReportFilterDTO;
import com.cseams.dto.StudentDTO;
import com.cseams.model.*;
import com.cseams.repository.UserRepository;
import com.cseams.service.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@PreAuthorize("hasRole('Admin')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private EventService eventService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditService auditService;

    // ==========================================
    // VIEW ROUTES (Thymeleaf Pages)
    // ==========================================
    
    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.getDashboardStats());
        model.addAttribute("recentLogs", auditService.getAllLogs().stream().limit(10).toList());
        return "admin/dashboard";
    }

    @GetMapping("/admin/students")
    public String studentsPage(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("departments", adminService.getAllDepartments());
        return "admin/students";
    }

    @GetMapping("/admin/staff")
    public String staffPage(Model model) {
        model.addAttribute("staffList", adminService.getAllStaff());
        model.addAttribute("departments", adminService.getAllDepartments());
        return "admin/staff";
    }

    @GetMapping("/admin/departments")
    public String departmentsPage(Model model) {
        model.addAttribute("departments", adminService.getAllDepartments());
        model.addAttribute("clubs", adminService.getAllClubs());
        model.addAttribute("staffList", adminService.getAllStaff());
        return "admin/departments";
    }

    @GetMapping("/admin/events")
    public String eventsPage(Model model) {
        model.addAttribute("events", eventService.getAllEvents());
        model.addAttribute("departments", adminService.getAllDepartments());
        model.addAttribute("staffList", adminService.getAllStaff());
        model.addAttribute("clubs", adminService.getAllClubs());
        return "admin/events";
    }

    @GetMapping("/admin/reports")
    public String reportsPage(Model model) {
        model.addAttribute("departments", adminService.getAllDepartments());
        return "admin/reports";
    }

    @GetMapping("/admin/points-config")
    public String pointsConfigPage(Model model) {
        model.addAttribute("configs", adminService.getAllPointsConfigs());
        return "admin/points-config";
    }

    // ==========================================
    // REST APIs (JSON & File Uploads)
    // ==========================================

    // --- Student Management ---
    @PostMapping("/api/admin/students")
    @ResponseBody
    public ResponseEntity<?> createStudent(@Valid @RequestBody StudentDTO dto) {
        try {
            Student student = studentService.createStudent(dto);
            return ResponseEntity.ok(student);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/admin/students/{id}")
    @ResponseBody
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentDTO dto) {
        try {
            Student student = studentService.updateStudent(id, dto);
            return ResponseEntity.ok(student);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/api/admin/students/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok(Map.of("message", "Student deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/api/admin/students/import")
    @ResponseBody
    public ResponseEntity<?> importStudents(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Please upload a valid CSV file."));
            }
            int count = studentService.importStudentsFromCsv(file.getInputStream());
            return ResponseEntity.ok(Map.of("message", "Successfully imported " + count + " students."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // --- Staff Management ---
    @PostMapping("/api/admin/staff")
    @ResponseBody
    public ResponseEntity<?> createStaff(@RequestBody Staff staff, @RequestParam("deptId") Long deptId, @RequestParam(value = "password", required = false) String password) {
        try {
            Staff saved = adminService.createStaff(staff, deptId, password);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/admin/staff/{id}")
    @ResponseBody
    public ResponseEntity<?> updateStaff(@PathVariable Long id, @RequestBody Staff staff, @RequestParam("deptId") Long deptId, @RequestParam(value = "password", required = false) String password) {
        try {
            Staff saved = adminService.updateStaff(id, staff, deptId, password);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/api/admin/staff/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteStaff(@PathVariable Long id) {
        try {
            adminService.deleteStaff(id);
            return ResponseEntity.ok(Map.of("message", "Staff coordinator deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // --- Department Management ---
    @PostMapping("/api/admin/departments")
    @ResponseBody
    public ResponseEntity<?> createDepartment(@RequestBody Department department) {
        try {
            Department saved = adminService.createDepartment(department);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/admin/departments/{id}")
    @ResponseBody
    public ResponseEntity<?> updateDepartment(@PathVariable Long id, @RequestBody Department deptDetails) {
        try {
            Department saved = adminService.updateDepartment(id, deptDetails);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/api/admin/departments/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteDepartment(@PathVariable Long id) {
        try {
            adminService.deleteDepartment(id);
            return ResponseEntity.ok(Map.of("message", "Department deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // --- Club Management ---
    @PostMapping("/api/admin/clubs")
    @ResponseBody
    public ResponseEntity<?> createClub(@RequestBody Club club, @RequestParam(value = "advisorStaffId", required = false) Long advisorStaffId) {
        try {
            Club saved = adminService.createClub(club, advisorStaffId);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/api/admin/clubs/{id}")
    @ResponseBody
    public ResponseEntity<?> updateClub(@PathVariable Long id, @RequestBody Club clubDetails, @RequestParam(value = "advisorStaffId", required = false) Long advisorStaffId) {
        try {
            Club saved = adminService.updateClub(id, clubDetails, advisorStaffId);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/api/admin/clubs/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteClub(@PathVariable Long id) {
        try {
            adminService.deleteClub(id);
            return ResponseEntity.ok(Map.of("message", "Club deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // --- Points Config ---
    @PutMapping("/api/admin/points-config/{id}")
    @ResponseBody
    public ResponseEntity<?> updatePointsConfig(@PathVariable Long id, @Valid @RequestBody PointsConfigDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User adminUser = userRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Admin not found"));
            PointsConfig config = adminService.updatePointsConfig(id, dto.getPointsValue(), adminUser);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // --- Reports Generation & Export ---
    @GetMapping("/api/admin/reports/events")
    public void exportEventsReport(
            @RequestParam(value = "startDate", required = false) String startStr,
            @RequestParam(value = "endDate", required = false) String endStr,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "format", defaultValue = "pdf") String format,
            HttpServletResponse response) throws Exception {

        ReportFilterDTO filter = ReportFilterDTO.builder()
                .startDate(startStr != null && !startStr.isEmpty() ? LocalDate.parse(startStr) : null)
                .endDate(endStr != null && !endStr.isEmpty() ? LocalDate.parse(endStr) : null)
                .category(category)
                .deptId(deptId)
                .format(format)
                .build();

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition", "attachment; filename=events_report.csv");
            Writer writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
            reportService.generateEventReportCsv(filter, writer);
            writer.flush();
        } else {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=events_report.pdf");
            reportService.generateEventReportPdf(filter, response.getOutputStream());
        }
    }

    @GetMapping("/api/admin/reports/participation")
    public void exportParticipationReport(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "yearOfStudy", required = false) Integer yearOfStudy,
            @RequestParam(value = "level", required = false) String level,
            @RequestParam(value = "format", defaultValue = "pdf") String format,
            HttpServletResponse response) throws Exception {

        ReportFilterDTO filter = ReportFilterDTO.builder()
                .category(category)
                .deptId(deptId)
                .yearOfStudy(yearOfStudy)
                .level(level)
                .format(format)
                .build();

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition", "attachment; filename=participation_report.csv");
            Writer writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
            reportService.generateParticipationReportCsv(filter, writer);
            writer.flush();
        } else {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=participation_report.pdf");
            reportService.generateParticipationReportPdf(filter, response.getOutputStream());
        }
    }

    @GetMapping("/api/admin/reports/leaderboard")
    public void exportLeaderboardReport(
            @RequestParam(value = "deptId", required = false) Long deptId,
            @RequestParam(value = "yearOfStudy", required = false) Integer yearOfStudy,
            @RequestParam(value = "format", defaultValue = "pdf") String format,
            HttpServletResponse response) throws Exception {

        ReportFilterDTO filter = ReportFilterDTO.builder()
                .deptId(deptId)
                .yearOfStudy(yearOfStudy)
                .format(format)
                .build();

        if ("csv".equalsIgnoreCase(format)) {
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition", "attachment; filename=leaderboard_report.csv");
            Writer writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
            reportService.generateLeaderboardReportCsv(filter, writer);
            writer.flush();
        } else {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=leaderboard_report.pdf");
            reportService.generateLeaderboardReportPdf(filter, response.getOutputStream());
        }
    }
}
