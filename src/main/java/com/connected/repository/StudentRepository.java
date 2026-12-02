package com.connected.repository;

import com.connected.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
    Optional<Student> findByEmailIgnoreCase(String email);
    List<Student> findByStatus(String status);
    List<Student> findByStatusIgnoreCase(String status);
    List<Student> findByStatusIgnoreCaseAndDepartmentIgnoreCase(String status, String department);
}
