package com.cseams.service;

import com.cseams.model.*;
import com.cseams.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class AdminService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PointsConfigRepository pointsConfigRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditService auditService;

    // --- Analytics Dashboard Stats ---
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", studentRepository.count());
        stats.put("totalStaff", staffRepository.count());
        stats.put("totalDepartments", departmentRepository.count());
        stats.put("totalClubs", clubRepository.count());
        stats.put("upcomingEvents", eventRepository.countByStatus(Event.EventStatus.Upcoming));
        stats.put("completedEvents", eventRepository.countByStatus(Event.EventStatus.Completed));
        return stats;
    }

    // --- Department Management ---
    public Department createDepartment(Department department) {
        if (departmentRepository.existsByDeptCode(department.getDeptCode())) {
            throw new RuntimeException("Department with code " + department.getDeptCode() + " already exists.");
        }
        department.setActive(true);
        Department saved = departmentRepository.save(department);
        auditService.log("Create Department", "Department", saved.getDeptId(), "Created department: " + saved.getDeptCode());
        return saved;
    }

    public Department updateDepartment(Long id, Department deptDetails) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        
        dept.setDeptName(deptDetails.getDeptName());
        dept.setHodName(deptDetails.getHodName());
        dept.setActive(deptDetails.isActive());
        
        Department saved = departmentRepository.save(dept);
        auditService.log("Update Department", "Department", saved.getDeptId(), "Updated department details for: " + saved.getDeptCode());
        return saved;
    }

    public void deleteDepartment(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        departmentRepository.delete(dept);
        auditService.log("Delete Department", "Department", id, "Deleted department: " + dept.getDeptCode());
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Optional<Department> getDepartmentById(Long id) {
        return departmentRepository.findById(id);
    }

    // --- Club Management ---
    public Club createClub(Club club, Long advisorStaffId) {
        if (advisorStaffId != null) {
            Staff advisor = staffRepository.findById(advisorStaffId)
                    .orElseThrow(() -> new RuntimeException("Advisor staff not found"));
            club.setAdvisor(advisor);
        }
        club.setActive(true);
        Club saved = clubRepository.save(club);
        auditService.log("Create Club", "Club", saved.getClubId(), "Created club: " + saved.getClubName());
        return saved;
    }

    public Club updateClub(Long id, Club clubDetails, Long advisorStaffId) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Club not found"));

        club.setClubName(clubDetails.getClubName());
        club.setCategory(clubDetails.getCategory());
        club.setActive(clubDetails.isActive());

        if (advisorStaffId != null) {
            Staff advisor = staffRepository.findById(advisorStaffId)
                    .orElseThrow(() -> new RuntimeException("Advisor staff not found"));
            club.setAdvisor(advisor);
        } else {
            club.setAdvisor(null);
        }

        Club saved = clubRepository.save(club);
        auditService.log("Update Club", "Club", saved.getClubId(), "Updated club details for: " + saved.getClubName());
        return saved;
    }

    public void deleteClub(Long id) {
        Club club = clubRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Club not found"));
        clubRepository.delete(club);
        auditService.log("Delete Club", "Club", id, "Deleted club: " + club.getClubName());
    }

    public List<Club> getAllClubs() {
        return clubRepository.findAll();
    }

    public Optional<Club> getClubById(Long id) {
        return clubRepository.findById(id);
    }

    // --- Staff Management ---
    public Staff createStaff(Staff staff, Long deptId, String password) {
        if (userRepository.existsByEmail(staff.getEmail())) {
            throw new RuntimeException("User with email " + staff.getEmail() + " already exists.");
        }

        Department dept = departmentRepository.findById(deptId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        // Generate username from email prefix
        String emailPrefix = staff.getEmail().split("@")[0];
        String username = "staff." + emailPrefix.toLowerCase();
        int suffix = 1;
        while (userRepository.existsByUsername(username)) {
            username = "staff." + emailPrefix.toLowerCase() + suffix;
            suffix++;
        }

        String rawPassword = (password != null && !password.isBlank()) ? password : "password123";

        // Create User
        User user = User.builder()
                .username(username)
                .email(staff.getEmail())
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(User.Role.Staff)
                .isActive(true)
                .build();
        user = userRepository.save(user);

        // Create Staff profile
        staff.setUser(user);
        staff.setDepartment(dept);
        Staff saved = staffRepository.save(staff);

        auditService.log("Create Staff", "Staff", saved.getStaffId(), "Created staff coordinator: " + saved.getFullName());
        return saved;
    }

    public Staff updateStaff(Long staffId, Staff staffDetails, Long deptId, String password) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff coordinator not found"));

        if (!staff.getEmail().equalsIgnoreCase(staffDetails.getEmail()) && 
            userRepository.existsByEmail(staffDetails.getEmail())) {
            throw new RuntimeException("User with email " + staffDetails.getEmail() + " already exists.");
        }

        Department dept = departmentRepository.findById(deptId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        User user = staff.getUser();
        user.setEmail(staffDetails.getEmail());
        if (password != null && !password.isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(password));
        }
        userRepository.save(user);

        staff.setFullName(staffDetails.getFullName());
        staff.setDepartment(dept);
        staff.setDesignation(staffDetails.getDesignation());
        staff.setEmail(staffDetails.getEmail());
        staff.setMobile(staffDetails.getMobile());

        Staff saved = staffRepository.save(staff);
        auditService.log("Update Staff", "Staff", saved.getStaffId(), "Updated staff details for: " + saved.getFullName());
        return saved;
    }

    public void deleteStaff(Long staffId) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff coordinator not found"));

        User user = staff.getUser();
        userRepository.delete(user); // Cascades to delete Staff coordinator profile
        auditService.log("Delete Staff", "Staff", staffId, "Deleted staff coordinator: " + staff.getFullName());
    }

    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    public Optional<Staff> getStaffById(Long id) {
        return staffRepository.findById(id);
    }

    public Optional<Staff> getStaffByUserId(Long userId) {
        return staffRepository.findByUser_UserId(userId);
    }

    // --- Points Configurations ---
    public List<PointsConfig> getAllPointsConfigs() {
        return pointsConfigRepository.findAll();
    }

    public PointsConfig updatePointsConfig(Long configId, int pointsValue, User adminUser) {
        PointsConfig config = pointsConfigRepository.findById(configId)
                .orElseThrow(() -> new RuntimeException("Points configuration not found"));

        config.setPointsValue(pointsValue);
        config.setUpdatedBy(adminUser);
        
        PointsConfig saved = pointsConfigRepository.save(config);
        auditService.logWithUser(adminUser, "Update Points Config", "PointsConfig", configId, 
                "Updated " + config.getLevel() + " - " + config.getPosition() + " to " + pointsValue + " points");
        return saved;
    }
}
