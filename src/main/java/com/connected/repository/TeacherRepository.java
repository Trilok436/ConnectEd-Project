package com.connected.repository;

import com.connected.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByEmail(String email);
    Optional<Teacher> findByEmailIgnoreCase(String email);
    List<Teacher> findByNameContainingIgnoreCaseOrSubjectContainingIgnoreCase(String name, String subject);
}
