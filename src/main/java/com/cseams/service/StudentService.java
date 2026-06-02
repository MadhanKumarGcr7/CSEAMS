package com.cseams.service;

import com.cseams.dto.StudentDTO;
import com.cseams.model.Department;
import com.cseams.model.Ranking;
import com.cseams.model.Student;
import com.cseams.model.User;
import com.cseams.repository.DepartmentRepository;
import com.cseams.repository.RankingRepository;
import com.cseams.repository.StudentRepository;
import com.cseams.repository.UserRepository;
import com.opencsv.CSVReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private RankingRepository rankingRepository;

    @Autowired
    private RankingService rankingService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditService auditService;

    public Student createStudent(StudentDTO dto) {
        if (studentRepository.existsByRollNumber(dto.getRollNumber())) {
            throw new RuntimeException("Student with roll number " + dto.getRollNumber() + " already exists.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("User with email " + dto.getEmail() + " already exists.");
        }

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        String rawPassword = dto.getPassword() != null && !dto.getPassword().isBlank() 
                ? dto.getPassword() : "password123";

        // Create User
        User user = User.builder()
                .username("stu." + dto.getRollNumber().toLowerCase())
                .email(dto.getEmail())
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(User.Role.Student)
                .isActive(true)
                .build();
        user = userRepository.save(user);

        // Create Student
        Student student = Student.builder()
                .user(user)
                .rollNumber(dto.getRollNumber())
                .fullName(dto.getFullName())
                .department(dept)
                .yearOfStudy(dto.getYearOfStudy())
                .email(dto.getEmail())
                .mobile(dto.getMobile())
                .profilePhoto(dto.getProfilePhoto())
                .build();
        student = studentRepository.save(student);

        // Create initial Ranking record
        Ranking ranking = Ranking.builder()
                .student(student)
                .totalPoints(0)
                .eventsCount(0)
                .build();
        rankingRepository.save(ranking);

        auditService.log("Create Student", "Student", student.getStudentId(), "Created student roll no: " + student.getRollNumber());
        
        // Recalculate rankings to include new student
        rankingService.recalculateRankings();

        return student;
    }

    public Student updateStudent(Long studentId, StudentDTO dto) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.getRollNumber().equalsIgnoreCase(dto.getRollNumber()) && 
            studentRepository.existsByRollNumber(dto.getRollNumber())) {
            throw new RuntimeException("Student with roll number " + dto.getRollNumber() + " already exists.");
        }

        if (!student.getEmail().equalsIgnoreCase(dto.getEmail()) && 
            userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("User with email " + dto.getEmail() + " already exists.");
        }

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        User user = student.getUser();
        user.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }
        userRepository.save(user);

        student.setRollNumber(dto.getRollNumber());
        student.setFullName(dto.getFullName());
        student.setDepartment(dept);
        student.setYearOfStudy(dto.getYearOfStudy());
        student.setEmail(dto.getEmail());
        student.setMobile(dto.getMobile());
        if (dto.getProfilePhoto() != null) {
            student.setProfilePhoto(dto.getProfilePhoto());
        }

        student = studentRepository.save(student);
        auditService.log("Update Student", "Student", student.getStudentId(), "Updated student details for: " + student.getRollNumber());

        // Recalculate rankings in case department/year changed
        rankingService.recalculateRankings();

        return student;
    }

    public void deleteStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        User user = student.getUser();
        userRepository.delete(user); // Cascades to student, points, rankings, etc.
        
        auditService.log("Delete Student", "Student", studentId, "Deleted student roll no: " + student.getRollNumber());

        // Recalculate rankings
        rankingService.recalculateRankings();
    }

    public Student getStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    public Student getStudentByUserId(Long userId) {
        return studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new RuntimeException("Student profile not found for user ID: " + userId));
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> searchStudents(String query) {
        if (query == null || query.isBlank()) {
            return getAllStudents();
        }
        return studentRepository.searchByNameOrRoll(query);
    }

    public int importStudentsFromCsv(InputStream inputStream) {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, java.nio.charset.StandardCharsets.UTF_8));
             CSVReader csvReader = new com.opencsv.CSVReaderBuilder(reader).withSkipLines(1).build()) {

            String[] nextLine;
            while ((nextLine = csvReader.readNext()) != null) {
                try {
                    if (nextLine.length < 5) {
                        continue;
                    }
                    String rollNumber = nextLine[0].trim().toUpperCase();
                    String fullName = nextLine[1].trim();
                    String deptCode = nextLine[2].trim().toUpperCase();
                    
                    int year;
                    try {
                        String yearStr = nextLine[3].trim().replaceAll("[^0-9]", ""); // Extract numbers only
                        if (yearStr.isEmpty()) yearStr = "1"; // default
                        year = Integer.parseInt(yearStr);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid year for roll " + rollNumber);
                        continue;
                    }
                    
                    String email = nextLine[4].trim().toLowerCase();
                    String mobile = nextLine.length > 5 ? nextLine[5].trim() : "";
                    if (mobile.length() > 15) {
                        mobile = mobile.substring(0, 15);
                    }

                    if (rollNumber.isEmpty() || email.isEmpty() || deptCode.isEmpty() || fullName.isEmpty()) {
                        continue;
                    }

                    if (studentRepository.existsByRollNumber(rollNumber) || userRepository.existsByEmail(email)) {
                        continue;
                    }

                    // Smart mapping for department code if they gave full name
                    if (deptCode.contains("INFORMATION TECHNOLOGY")) deptCode = "IT";
                    else if (deptCode.contains("COMPUTER SCIENCE")) deptCode = "CSE";
                    else if (deptCode.contains("ELECTRONICS & COMMUNICATION") || deptCode.contains("ECE")) deptCode = "ECE";
                    else if (deptCode.contains("MECHANICAL")) deptCode = "MECH";
                    else if (deptCode.contains("CIVIL")) deptCode = "CIVIL";
                    else if (deptCode.contains("ELECTRICAL & ELECTRONICS") || deptCode.contains("EEE")) deptCode = "EEE";
                    else if (deptCode.contains("CYBER")) deptCode = "CYBER";
                    else if (deptCode.contains("ARTIFICIAL INTELLIGENCE") || deptCode.contains("AI-DS") || deptCode.contains("AIDS")) deptCode = "AI-DS";
                    else if (deptCode.contains("ADVANCED COMMUNICATION")) deptCode = "ACT";
                    else if (deptCode.contains("VLSI")) deptCode = "VLSI";
                    else if (deptCode.contains("MCA") || deptCode.contains("MASTER OF COMPUTER")) deptCode = "MCA";

                    Optional<Department> deptOpt = departmentRepository.findByDeptCode(deptCode);
                    if (deptOpt.isEmpty()) {
                        System.err.println("Department not found: " + deptCode);
                        continue;
                    }
                    
                    String username = "stu." + rollNumber.toLowerCase();
                    if (userRepository.existsByUsername(username)) {
                        continue;
                    }

                    // Create User
                    User user = User.builder()
                            .username(username)
                            .email(email)
                            .passwordHash(passwordEncoder.encode("password123"))
                            .role(User.Role.Student)
                            .isActive(true)
                            .build();
                    user = userRepository.save(user);

                    // Create Student
                    Student student = Student.builder()
                            .user(user)
                            .rollNumber(rollNumber)
                            .fullName(fullName)
                            .department(deptOpt.get())
                            .yearOfStudy(year)
                            .email(email)
                            .mobile(mobile)
                            .build();
                    studentRepository.save(student);

                    // Create initial ranking
                    Ranking ranking = Ranking.builder()
                            .student(student)
                            .totalPoints(0)
                            .eventsCount(0)
                            .build();
                    rankingRepository.save(ranking);

                    count++;
                } catch (Exception rowEx) {
                    System.err.println("Error importing row: " + rowEx.getMessage());
                    // Continue with the next row
                }
            }
            if (count > 0) {
                rankingService.recalculateRankings();
                auditService.log("Bulk Import Students", "Student", null, "Bulk imported " + count + " students");
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to import CSV: " + e.getMessage(), e);
        }
        return count;
    }
}
