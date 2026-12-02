package com.connected.repository;

import com.connected.model.ClassSubject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassSubjectRepository extends JpaRepository<ClassSubject, Long> {
    List<ClassSubject> findByDepartmentIgnoreCaseOrderByCodeAsc(String department);
    List<ClassSubject> findByTeacherEmailIgnoreCaseOrderByCodeAsc(String teacherEmail);
    List<ClassSubject> findAllByOrderByCodeAsc();
}
