package com.cseams.repository;

import com.cseams.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByRollNumber(String rollNumber);

    Optional<Student> findByUser_UserId(Long userId);

    boolean existsByRollNumber(String rollNumber);

    List<Student> findByDepartment_DeptId(Long deptId);

    List<Student> findByYearOfStudy(int year);

    List<Student> findByDepartment_DeptIdAndYearOfStudy(Long deptId, int year);

    @Query("SELECT s FROM Student s WHERE LOWER(s.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Student> searchByNameOrRoll(@Param("q") String query);
}
