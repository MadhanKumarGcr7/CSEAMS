package com.cseams.repository;

import com.cseams.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByIsActiveTrue();
    boolean existsByDeptCode(String deptCode);
    java.util.Optional<Department> findByDeptCode(String deptCode);
}
