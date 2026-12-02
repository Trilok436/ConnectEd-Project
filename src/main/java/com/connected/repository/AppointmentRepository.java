package com.connected.repository;

import com.connected.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByStudentEmailOrderByCreatedAtDesc(String studentEmail);
    List<Appointment> findByStudentEmailIgnoreCaseOrderByCreatedAtDesc(String studentEmail);
    List<Appointment> findByTeacherEmailOrderByCreatedAtDesc(String teacherEmail);
    List<Appointment> findByTeacherEmailIgnoreCaseOrderByCreatedAtDesc(String teacherEmail);
    List<Appointment> findByMeetingTypeIgnoreCaseOrderByScheduledDateDesc(String meetingType);
    Optional<Appointment> findByMeetSpaceName(String meetSpaceName);
    Optional<Appointment> findByMeetingCode(String meetingCode);
    Optional<Appointment> findByGoogleEventId(String googleEventId);
}
