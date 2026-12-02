package com.connected.controller;

import com.connected.model.*;
import com.connected.repository.*;
import com.connected.service.GoogleCalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppUserRepository userRepository;
    private final GoogleCalendarService googleCalendarService;

    public AdminController(
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            AppointmentRepository appointmentRepository,
            AppUserRepository userRepository,
            GoogleCalendarService googleCalendarService) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        List<Student> pendingStudents = studentRepository.findByStatus("Pending");
        return ResponseEntity.ok(Map.of(
                "totalStudents", studentRepository.count(),
                "totalTeachers", teacherRepository.count(),
                "totalAppointments", appointmentRepository.count(),
                "pendingStudents", pendingStudents,
                "teachers", teacherRepository.findAll(),
                "students", studentRepository.findAll()
        ));
    }

    @PostMapping("/students/{id}/approve")
    public ResponseEntity<?> approveStudent(@PathVariable Long id) {
        return studentRepository.findById(id).map(student -> {
            student.setStatus("Approved");
            studentRepository.save(student);
            userRepository.findByEmailIgnoreCase(student.getEmail()).ifPresent(user -> {
                user.setApproved(true);
                userRepository.save(user);
            });
            return ResponseEntity.ok(Map.of("success", true, "message", "Student approved"));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        studentRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/teachers")
    public ResponseEntity<Teacher> addTeacher(@RequestBody Teacher teacher) {
        Teacher saved = teacherRepository.save(teacher);
        userRepository.findByEmailIgnoreCase(saved.getEmail()).ifPresent(user -> {
            user.setRole(UserRole.TEACHER);
            user.setApproved(true);
            userRepository.save(user);
        });
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/teachers/{id}")
    public ResponseEntity<Teacher> updateTeacher(@PathVariable Long id, @RequestBody Teacher updated) {
        return teacherRepository.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setAge(updated.getAge());
            existing.setExperience(updated.getExperience());
            existing.setDegree(updated.getDegree());
            existing.setJoiningDate(updated.getJoiningDate());
            existing.setObjective(updated.getObjective());
            existing.setSubject(updated.getSubject());
            existing.setContact(updated.getContact());
            existing.setPhotoUrl(updated.getPhotoUrl());
            existing.setAddress(updated.getAddress());
            existing.setSalary(updated.getSalary());
            return ResponseEntity.ok(teacherRepository.save(existing));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/teachers/{id}")
    public ResponseEntity<?> deleteTeacher(@PathVariable Long id) {
        if (!teacherRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        teacherRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @GetMapping("/users")
    public ResponseEntity<List<AppUser>> allUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> body) {
        UserRole role = UserRole.valueOf(body.get("role").toUpperCase());
        return userRepository.findById(id).map(user -> {
            user.setRole(role);
            user.setApproved(true);
            userRepository.save(user);

            if (role == UserRole.TEACHER && teacherRepository.findByEmailIgnoreCase(user.getEmail()).isEmpty()) {
                Teacher t = new Teacher();
                t.setName(user.getName());
                t.setEmail(user.getEmail());
                teacherRepository.save(t);
            } else if (role == UserRole.STUDENT) {
                studentRepository.findByEmailIgnoreCase(user.getEmail()).ifPresentOrElse(s -> {
                    s.setStatus("Approved");
                    studentRepository.save(s);
                }, () -> {
                    Student s = new Student();
                    s.setName(user.getName());
                    s.setEmail(user.getEmail());
                    s.setStatus("Approved");
                    studentRepository.save(s);
                });
            }

            return ResponseEntity.ok(Map.of("success", true, "role", role.name()));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> allAppointments() {
        return ResponseEntity.ok(appointmentRepository.findAll());
    }

    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable Long id) {
        return appointmentRepository.findById(id).map(appt -> {
            if (appt.getGoogleEventId() != null) {
                String orgEmail = appt.getOrganizerEmail() != null ? appt.getOrganizerEmail() : appt.getTeacherEmail();
                userRepository.findByEmailIgnoreCase(orgEmail)
                        .ifPresent(organizer -> googleCalendarService.deleteEvent(organizer, appt.getGoogleEventId()));
            }
            appointmentRepository.delete(appt);
            return ResponseEntity.ok(Map.of("success", true));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
