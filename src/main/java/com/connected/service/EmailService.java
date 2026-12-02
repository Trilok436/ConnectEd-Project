package com.connected.service;

import com.connected.model.Appointment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Email delivery service using Spring Mail (SMTP) with safe fallback when SMTP is not configured.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("EEE, dd MMM yyyy hh:mm a z").withZone(ZoneId.of("Asia/Kolkata"));

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username:}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public boolean isConfigured() {
        return fromAddress != null && !fromAddress.isBlank();
    }

    public boolean sendEmail(String to, String subject, String text) {
        if (!isConfigured()) {
            log.info("SMTP mail.username is not configured; skipping SMTP send to {} (subject={})", to, subject);
            return false;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            log.info("Sent email to {} (subject={})", to, subject);
            return true;
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new IllegalStateException("Email delivery failed: " + e.getMessage(), e);
        }
    }

    @Async
    public void notifyMeetingScheduled(Collection<String> recipients, Appointment appt) {
        if (recipients == null || recipients.isEmpty() || appt == null) {
            return;
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String r : recipients) {
            if (r != null && r.contains("@")) {
                unique.add(r.trim().toLowerCase());
            }
        }
        if (unique.isEmpty()) {
            return;
        }

        String kind = "CLASS".equalsIgnoreCase(appt.getMeetingType()) ? "Class Meeting" : "Doubt Session";
        String subjectLine = "ConnectEd " + kind + " Scheduled: " + appt.getTopic();
        String when = appt.getScheduledDate() != null ? FMT.format(appt.getScheduledDate()) : "TBA";
        String body = "Hello,\n\n"
                + "A ConnectEd " + kind + " has been scheduled.\n\n"
                + "Topic: " + appt.getTopic() + "\n"
                + (appt.getSubjectName() != null && !appt.getSubjectName().isBlank() ? "Subject: " + appt.getSubjectName() + "\n" : "")
                + (appt.getDepartment() != null && !appt.getDepartment().isBlank() ? "Department/Class: " + appt.getDepartment() + "\n" : "")
                + "Teacher: " + appt.getTeacherEmail() + "\n"
                + "Scheduled Time: " + when + "\n"
                + (appt.getMeetLink() != null && !appt.getMeetLink().isBlank() ? "Google Meet Link: " + appt.getMeetLink() + "\n" : "")
                + (appt.getDescription() != null && !appt.getDescription().isBlank() ? "\nNotes: " + appt.getDescription() + "\n" : "")
                + "\nBest regards,\nConnectEd Platform";

        for (String recipient : unique) {
            try {
                if (isConfigured()) {
                    sendEmail(recipient, subjectLine, body);
                } else {
                    log.info("[Meeting Email Notification (SMTP unconfigured)] To={} | Subject={} | Meet={}",
                            recipient, subjectLine, appt.getMeetLink());
                }
            } catch (Exception e) {
                log.warn("Could not email meeting notification to {}: {}", recipient, e.getMessage());
            }
        }
    }
}
