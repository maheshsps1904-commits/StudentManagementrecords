package com.campus.studentmanagement.repository;

import com.campus.studentmanagement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("""
            SELECT s FROM Student s
            WHERE (:deptId IS NULL OR s.department.id = :deptId)
              AND (LOWER(s.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Student> search(@Param("keyword") String keyword,
                         @Param("deptId") Long deptId,
                         Pageable pageable);

    Optional<Student> findByEmail(String email);

    Optional<Student> findByRollNumber(String rollNumber);

    long countByStatus(String status);

    List<Student> findTop5ByOrderByIdDesc();
}
