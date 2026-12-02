package com.connected.controller;

import com.connected.model.AppUser;
import com.connected.model.Appointment;
import com.connected.model.Teacher;
import com.connected.repository.AppUserRepository;
import com.connected.repository.AppointmentRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import com.connected.service.GoogleCalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeacherRepository teacherRepository;
    private final AppointmentRepository appointmentRepository;
    private final StudentRepository studentRepository;
    private final AppUserRepository userRepository;
    private final GoogleCalendarService googleCalendarService;

    public TeacherController(
            TeacherRepository teacherRepository,
            AppointmentRepository appointmentRepository,
            StudentRepository studentRepository,
            AppUserRepository userRepository,
            GoogleCalendarService googleCalendarService) {
        this.teacherRepository = teacherRepository;
        this.appointmentRepository = appointmentRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("/profile")
    public ResponseEntity<Teacher> profile(Authentication auth) {
        return teacherRepository.findByEmailIgnoreCase(auth.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/profile")
    public ResponseEntity<Teacher> updateProfile(@RequestBody Teacher updated, Authentication auth) {
        return teacherRepository.findByEmailIgnoreCase(auth.getName()).map(existing -> {
            existing.setName(updated.getName());
            existing.setContact(updated.getContact());
            existing.setObjective(updated.getObjective());
            existing.setSubject(updated.getSubject());
            existing.setExperience(updated.getExperience());
            existing.setDegree(updated.getDegree());
            existing.setAddress(updated.getAddress());
            return ResponseEntity.ok(teacherRepository.save(existing));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> myAppointments(Authentication auth) {
        return ResponseEntity.ok(appointmentRepository.findByTeacherEmailOrderByCreatedAtDesc(auth.getName()));
    }

    @PostMapping("/appointments/{id}/schedule")
    public ResponseEntity<?> scheduleAndCreateMeet(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication auth) {

        Instant scheduledDate = Instant.parse(body.get("scheduledDate"));

        return appointmentRepository.findById(id).map(appt -> {
            appt.setScheduledDate(scheduledDate);
            appt.setStatus("Scheduled");

            AppUser organizer = userRepository.findByEmailIgnoreCase(auth.getName())
                    .or(() -> userRepository.findByEmailIgnoreCase(appt.getTeacherEmail()))
                    .orElse(null);

            if (organizer != null) {
                appt.setOrganizerEmail(organizer.getEmail());
            }

            GoogleCalendarService.CalendarMeetingResult meetResult =
                    googleCalendarService.createMeetEvent(organizer, appt);

            if (meetResult != null) {
                appt.setGoogleEventId(meetResult.eventId());
                appt.setMeetLink(meetResult.meetLink());
                appt.setMeetSpaceName(meetResult.meetSpaceName());
                appt.setMeetingCode(meetResult.meetingCode());
                appt.setWorkspaceSubscriptionName(meetResult.workspaceSubscriptionName());
            }

            Appointment saved = appointmentRepository.save(appt);
            return ResponseEntity.ok(saved);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/students")
    public ResponseEntity<?> listStudents() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    @PostMapping("/meetings")
    public ResponseEntity<?> createDirectMeeting(@RequestBody Map<String, String> body, Authentication auth) {
        String title = body.getOrDefault("title", body.getOrDefault("topic", "")).trim();
        if (title.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Meeting title is required."));
        }
        AppUser organizer = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
        if (organizer == null || (organizer.getGoogleAccessToken() == null && organizer.getGoogleRefreshToken() == null)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Google account not connected. Visit /connect-google first."
            ));
        }

        Instant start = body.get("startDateTime") != null && !body.get("startDateTime").isBlank()
                ? Instant.parse(body.get("startDateTime"))
                : Instant.now().plus(1, java.time.temporal.ChronoUnit.HOURS);
        Instant end = body.get("endDateTime") != null && !body.get("endDateTime").isBlank()
                ? Instant.parse(body.get("endDateTime"))
                : start.plus(45, java.time.temporal.ChronoUnit.MINUTES);

        String studentEmail = body.getOrDefault("studentEmail", "");
        Appointment appt = new Appointment();
        appt.setTopic(title);
        appt.setDescription(body.getOrDefault("description", ""));
        appt.setTeacherEmail(organizer.getEmail());
        appt.setOrganizerEmail(organizer.getEmail());
        appt.setStudentEmail(!studentEmail.isBlank() ? studentEmail.trim().toLowerCase() : organizer.getEmail());
        appt.setPreferredDate(start);
        appt.setScheduledDate(start);
        appt.setEndDate(end);
        appt.setStatus("Scheduled");

        GoogleCalendarService.CalendarMeetingResult meetResult =
                googleCalendarService.createMeetEvent(organizer, appt, body.get("timeZone"));
        if (meetResult != null) {
            appt.setGoogleEventId(meetResult.eventId());
            appt.setMeetLink(meetResult.meetLink());
            appt.setMeetSpaceName(meetResult.meetSpaceName());
            appt.setMeetingCode(meetResult.meetingCode());
            appt.setWorkspaceSubscriptionName(meetResult.workspaceSubscriptionName());
        }
        return ResponseEntity.ok(appointmentRepository.save(appt));
    }
}
