package com.campus.studentmanagement.repository;

import com.campus.studentmanagement.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByCode(String code);

    Optional<Department> findByName(String name);

    /** Rows of [code, studentCount] for the dashboard chart. */
    @Query("SELECT d.code, COUNT(s) FROM Department d LEFT JOIN d.students s GROUP BY d.id, d.code ORDER BY d.code")
    List<Object[]> countStudentsByDepartment();
}
