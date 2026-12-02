package com.connected.controller;

import com.connected.model.ClassSubject;
import com.connected.model.Teacher;
import com.connected.repository.ClassSubjectRepository;
import com.connected.repository.TeacherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    private final ClassSubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    public SubjectController(ClassSubjectRepository subjectRepository, TeacherRepository teacherRepository) {
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
    }

    @GetMapping
    public ResponseEntity<List<ClassSubject>> listSubjects(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String teacherEmail) {
        if (teacherEmail != null && !teacherEmail.isBlank()) {
            return ResponseEntity.ok(subjectRepository.findByTeacherEmailIgnoreCaseOrderByCodeAsc(teacherEmail.trim()));
        }
        if (department != null && !department.isBlank() && !"ALL".equalsIgnoreCase(department)) {
            return ResponseEntity.ok(subjectRepository.findByDepartmentIgnoreCaseOrderByCodeAsc(department.trim()));
        }
        return ResponseEntity.ok(subjectRepository.findAllByOrderByCodeAsc());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<?> createSubject(@RequestBody Map<String, Object> body, Authentication auth) {
        String code = str(body.get("code"));
        String name = str(body.get("name"));
        if (code.isBlank() || name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Subject code and name are required."));
        }
        String teacherEmail = str(body.get("teacherEmail"));
        if (teacherEmail.isBlank() && auth != null) {
            teacherEmail = auth.getName();
        }
        Teacher teacher = teacherRepository.findByEmailIgnoreCase(teacherEmail).orElse(null);

        ClassSubject subject = new ClassSubject();
        subject.setCode(code.toUpperCase());
        subject.setName(name);
        subject.setDepartment(str(body.get("department")).isBlank() ? "ALL" : str(body.get("department")).toUpperCase());
        subject.setCourse(str(body.get("course")));
        subject.setDescription(str(body.get("description")));
        subject.setTeacherEmail(teacherEmail.toLowerCase());
        subject.setTeacherName(teacher != null ? teacher.getName() : str(body.get("teacherName")));
        if (body.get("studyYear") != null && !body.get("studyYear").toString().isBlank()) {
            try {
                subject.setStudyYear(Integer.parseInt(body.get("studyYear").toString()));
            } catch (NumberFormatException ignored) {}
        }

        return ResponseEntity.ok(subjectRepository.save(subject));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<?> deleteSubject(@PathVariable Long id) {
        if (!subjectRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        subjectRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    private String str(Object o) {
        return o != null ? o.toString().trim() : "";
    }
}
