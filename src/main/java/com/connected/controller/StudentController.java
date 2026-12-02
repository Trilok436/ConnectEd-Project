package com.connected.controller;

import com.connected.model.Appointment;
import com.connected.model.Student;
import com.connected.model.Teacher;
import com.connected.repository.AppointmentRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AppointmentRepository appointmentRepository;

    public StudentController(
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            AppointmentRepository appointmentRepository) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/profile")
    public ResponseEntity<Student> profile(Authentication auth) {
        return studentRepository.findByEmailIgnoreCase(auth.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/profile")
    public ResponseEntity<Student> updateProfile(@RequestBody Student updated, Authentication auth) {
        return studentRepository.findByEmailIgnoreCase(auth.getName()).map(existing -> {
            existing.setContact(updated.getContact());
            existing.setDepartment(updated.getDepartment());
            existing.setCourse(updated.getCourse());
            existing.setStudyYear(updated.getStudyYear());
            existing.setAge(updated.getAge());
            existing.setAddress(updated.getAddress());
            return ResponseEntity.ok(studentRepository.save(existing));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<Teacher>> searchTeachers(@RequestParam(required = false, defaultValue = "") String q) {
        if (q.isBlank()) {
            return ResponseEntity.ok(teacherRepository.findAll());
        }
        return ResponseEntity.ok(teacherRepository.findByNameContainingIgnoreCaseOrSubjectContainingIgnoreCase(q, q));
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> myAppointments(Authentication auth) {
        String email = auth.getName();
        String dept = studentRepository.findByEmailIgnoreCase(email).map(Student::getDepartment).orElse(null);
        List<Appointment> mine = appointmentRepository.findByStudentEmailIgnoreCaseOrderByCreatedAtDesc(email);
        List<Appointment> classMeetings = appointmentRepository.findByMeetingTypeIgnoreCaseOrderByScheduledDateDesc("CLASS")
                .stream()
                .filter(c -> c.getDepartment() == null || c.getDepartment().isBlank()
                        || "ALL".equalsIgnoreCase(c.getDepartment())
                        || (dept != null && dept.equalsIgnoreCase(c.getDepartment())))
                .toList();
        java.util.Map<Long, Appointment> merged = new java.util.LinkedHashMap<>();
        for (Appointment a : classMeetings) merged.put(a.getId(), a);
        for (Appointment a : mine) merged.put(a.getId(), a);
        return ResponseEntity.ok(new java.util.ArrayList<>(merged.values()));
    }

    @PostMapping("/appointments")
    public ResponseEntity<Appointment> bookAppointment(@RequestBody Map<String, String> body, Authentication auth) {
        Appointment appt = new Appointment();
        appt.setTopic(body.get("topic"));
        appt.setTeacherEmail(body.get("teacherEmail"));
        appt.setStudentEmail(auth.getName());
        if (body.get("preferredDate") != null && !body.get("preferredDate").isBlank()) {
            appt.setPreferredDate(Instant.parse(body.get("preferredDate")));
        }
        appt.setStatus("Pending");
        return ResponseEntity.ok(appointmentRepository.save(appt));
    }

    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id, Authentication auth) {
        return appointmentRepository.findById(id)
                .filter(appt -> appt.getStudentEmail().equalsIgnoreCase(auth.getName()))
                .map(appt -> {
                    appointmentRepository.delete(appt);
                    return ResponseEntity.ok(Map.of("success", true));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
