package com.connected.controller;

import com.connected.model.*;
import com.connected.repository.*;
import com.connected.security.JwtService;
import com.connected.service.EmailService;
import com.connected.service.GoogleCalendarService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Spring Boot controller preserving all original ConnectEd JSP/Servlet endpoints and JSON contracts
 * while backing them with JPA (Neon PostgreSQL), Spring Security, and Google Meet/Calendar/PubSub.
 */
@Controller
public class LegacyConnectEdController {

    private static final Logger log = LoggerFactory.getLogger(LegacyConnectEdController.class);

    private final AppUserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final GoogleCalendarService googleCalendarService;
    private final EmailService emailService;
    private final String adminEmail;

    public LegacyConnectEdController(
            AppUserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            AppointmentRepository appointmentRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            GoogleCalendarService googleCalendarService,
            EmailService emailService,
            @Value("${app.admin.email:}") String adminEmail) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.appointmentRepository = appointmentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.googleCalendarService = googleCalendarService;
        this.emailService = emailService;
        this.adminEmail = adminEmail;
    }

    // ==================== HOME ====================

    @GetMapping("/")
    public String home() {
        return "forward:/Index.jsp";
    }

    // ==================== LOGIN / REGISTER / LOGOUT / OTP ====================

    @GetMapping("/loggin")
    public void loginGet(HttpServletRequest request, HttpServletResponse response, Authentication auth) throws IOException {
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            Optional<AppUser> userOpt = userRepository.findByEmailIgnoreCase(auth.getName());
            if (userOpt.isPresent()) {
                AppUser u = userOpt.get();
                if (u.getRole() == UserRole.ADMIN) {
                    response.sendRedirect(request.getContextPath() + "/Admin/Dashboard.jsp");
                    return;
                } else if (u.getRole() == UserRole.TEACHER) {
                    response.sendRedirect(request.getContextPath() + "/Teacher/TeacherDashBoard.jsp");
                    return;
                } else {
                    response.sendRedirect(request.getContextPath() + (u.isApproved() ? "/Students/StudentDashboard.jsp" : "/Students/Status.jsp"));
                    return;
                }
            }
        }
        response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
    }

    @PostMapping("/loggin")
    public void loginPost(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String designation,
            HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        String normalizedEmail = email.trim().toLowerCase();
        Optional<AppUser> userOpt = userRepository.findByEmailIgnoreCase(normalizedEmail);

        if (userOpt.isEmpty()) {
            request.setAttribute("notvalid", "This account not exists... !!");
            request.getRequestDispatcher("/UniversalLogin.jsp").forward(request, response);
            return;
        }

        AppUser user = userOpt.get();
        if (user.getPasswordHash() == null) {
            request.setAttribute("notvalid", "This account uses Google Sign-In. Please click 'Sign in with Google' below or reset password.");
            request.setAttribute("email", email);
            request.getRequestDispatcher("/UniversalLogin.jsp").forward(request, response);
            return;
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            request.setAttribute("msg", "Forgotten Password!!");
            request.setAttribute("email", email);
            request.getRequestDispatcher("/UniversalLogin.jsp").forward(request, response);
            return;
        }

        UserRole requestedRole;
        try {
            requestedRole = UserRole.valueOf(designation.trim().toUpperCase());
        } catch (Exception e) {
            request.setAttribute("notvalid", "Invalid role selected.");
            request.getRequestDispatcher("/UniversalLogin.jsp").forward(request, response);
            return;
        }

        if (user.getRole() != requestedRole) {
            request.setAttribute("notvalid", "Account role is " + user.getRole().name() + ", not " + requestedRole.name() + ".");
            request.getRequestDispatcher("/UniversalLogin.jsp").forward(request, response);
            return;
        }

        authenticateSessionAndCookie(user, request, response);

        if (requestedRole == UserRole.STUDENT) {
            Student st = studentRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);
            boolean approved = user.isApproved() || (st != null && "Approved".equalsIgnoreCase(st.getStatus()));
            if (approved) {
                request.getSession(true).setAttribute("User", user.getEmail());
                response.sendRedirect(request.getContextPath() + "/Students/StudentDashboard.jsp");
            } else {
                if (st == null) {
                    st = new Student();
                    st.setEmail(user.getEmail());
                    st.setName(user.getName());
                    st.setStatus("Pending");
                    st = studentRepository.save(st);
                }
                request.getSession(true).setAttribute("User", st);
                response.sendRedirect(request.getContextPath() + "/Students/Status.jsp");
            }
        } else if (requestedRole == UserRole.TEACHER) {
            Teacher tc = teacherRepository.findByEmailIgnoreCase(normalizedEmail).orElseGet(() -> {
                Teacher t = new Teacher();
                t.setEmail(user.getEmail());
                t.setName(user.getName());
                return teacherRepository.save(t);
            });
            request.getSession(true).setAttribute("User", tc);
            response.sendRedirect(request.getContextPath() + "/Teacher/TeacherDashBoard.jsp");
        } else {
            request.getSession(true).setAttribute("User", user);
            response.sendRedirect(request.getContextPath() + "/Admin/Dashboard.jsp");
        }
    }

    @PostMapping("/registerr")
    public void registerStudent(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String name,
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String contact,
            @RequestParam(required = false) Integer age,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String program,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Integer year,
            HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            request.setAttribute("error", "Email already registered. Please login.");
            request.getRequestDispatcher("/Students/RegisterationPage.jsp").forward(request, response);
            return;
        }

        AppUser user = new AppUser();
        user.setEmail(normalizedEmail);
        user.setName(name.trim());
        user.setProvider("local");
        user.setPasswordHash(passwordEncoder.encode(password));

        boolean isBootstrapAdmin = (adminEmail != null && !adminEmail.isBlank() && adminEmail.equalsIgnoreCase(normalizedEmail))
                || userRepository.count() == 0;

        if (isBootstrapAdmin) {
            user.setRole(UserRole.ADMIN);
            user.setApproved(true);
            user = userRepository.save(user);
            authenticateSessionAndCookie(user, request, response);
            request.getSession(true).setAttribute("User", user);
            response.sendRedirect(request.getContextPath() + "/Admin/Dashboard.jsp");
            return;
        }

        user.setRole(UserRole.STUDENT);
        user.setApproved(false);
        user = userRepository.save(user);

        Student st = studentRepository.findByEmailIgnoreCase(normalizedEmail).orElseGet(Student::new);
        st.setName(name.trim());
        st.setEmail(normalizedEmail);
        st.setContact(contact);
        st.setAge(age);
        st.setAddress(address);
        st.setCourse(program);
        st.setDepartment(department);
        st.setStudyYear(year);
        st.setStatus("Pending");
        st = studentRepository.save(st);

        authenticateSessionAndCookie(user, request, response);
        request.getSession(true).setAttribute("User", st);
        response.sendRedirect(request.getContextPath() + "/Students/Status.jsp");
    }

    @RequestMapping(value = "/Logout", method = {RequestMethod.GET, RequestMethod.POST})
    public void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        ResponseCookie cookie = ResponseCookie.from("CONNECTED_JWT", "")
                .httpOnly(true).path("/").maxAge(0).sameSite("Lax").build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
    }

    @PostMapping("/SendOtp")
    public void sendOtp(
            @RequestParam String email,
            @RequestParam String designation,
            HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        String normalizedEmail = email.trim().toLowerCase();
        int otp = (int) (Math.random() * 900000) + 100000;
        HttpSession session = request.getSession(true);
        session.setAttribute("otp", otp);
        session.setAttribute("email", normalizedEmail);
        session.setAttribute("designation", designation);

        try {
            boolean sent = emailService.sendEmail(
                    normalizedEmail,
                    "ConnectEd Password Reset OTP",
                    "Your ConnectEd password reset OTP is: " + otp
            );
            if (sent) {
                request.setAttribute("msg", "OTP sent successfully to " + normalizedEmail + ".");
            } else {
                log.info("Generated password reset OTP for {} ({}): {}", normalizedEmail, designation, otp);
                request.setAttribute("msg", "SMTP not configured (set MAIL_USERNAME & MAIL_PASSWORD). Local OTP: " + otp);
            }
            request.setAttribute("showOtp", "true");
        } catch (Exception e) {
            log.error("Failed to send OTP email to {}", normalizedEmail, e);
            request.setAttribute("error", "Failed to send OTP email: " + e.getMessage());
        }

        request.setAttribute("email", normalizedEmail);
        request.setAttribute("designation", designation);
        request.getRequestDispatcher("/Reset.jsp").forward(request, response);
    }

    @PostMapping("/VerifyOtp")
    public void verifyOtp(
            @RequestParam String otp,
            HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Object otpObj = session != null ? session.getAttribute("otp") : null;
        String email = session != null ? (String) session.getAttribute("email") : null;
        String designation = session != null ? (String) session.getAttribute("designation") : null;

        if (otpObj != null && String.valueOf(otpObj).equals(otp.trim())) {
            request.setAttribute("email", email);
            request.setAttribute("designation", designation);
            request.getRequestDispatcher("/Update.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Invalid OTP! Please try again.");
            request.setAttribute("showOtp", "true");
            request.setAttribute("email", email);
            request.setAttribute("designation", designation);
            request.getRequestDispatcher("/Reset.jsp").forward(request, response);
        }
    }

    @PostMapping("/ResetPassword")
    public void resetPassword(
            @RequestParam String email,
            @RequestParam String designation,
            @RequestParam String confirmPassword,
            HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        Optional<AppUser> userOpt = userRepository.findByEmailIgnoreCase(email.trim());
        if (userOpt.isPresent()) {
            AppUser user = userOpt.get();
            user.setPasswordHash(passwordEncoder.encode(confirmPassword));
            userRepository.save(user);
            request.setAttribute("email", email);
        } else {
            request.setAttribute("notvalid", "Account not found for " + email);
        }
        request.getRequestDispatcher("/UniversalLogin.jsp").forward(request, response);
    }

    // ==================== ADMIN LEGACY ENDPOINTS ====================

    @GetMapping("/AdminDashboardApi")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> adminDashboardApi() {
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("total_Student", studentRepository.count());
        dto.put("total_Teacher", teacherRepository.count());
        dto.put("total_Appointments", appointmentRepository.count());
        dto.put("pendingStudents", studentRepository.findByStatus("Pending"));
        dto.put("teachers", teacherRepository.findAll());
        dto.put("students", studentRepository.findAll());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/ApproveStudent")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> approveStudent(@RequestParam Long id) {
        return studentRepository.findById(id).map(student -> {
            student.setStatus("Approved");
            studentRepository.save(student);
            userRepository.findByEmailIgnoreCase(student.getEmail()).ifPresent(user -> {
                user.setApproved(true);
                userRepository.save(user);
            });
            return ResponseEntity.<Map<String, Object>>ok(Map.of("success", true));
        }).orElseGet(() -> ResponseEntity.ok(Map.of("success", false, "message", "Student not found")));
    }

    @RequestMapping(value = "/ManageTeachers", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public ResponseEntity<List<Teacher>> manageTeachers() {
        return ResponseEntity.ok(teacherRepository.findAll());
    }

    @PostMapping("/AddTeacher")
    public void addTeacher(
            @RequestParam String name,
            @RequestParam(required = false) Integer age,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String degree,
            @RequestParam(required = false) String joiningDate,
            @RequestParam String password,
            @RequestParam(required = false) String objective,
            @RequestParam(required = false) String subject,
            @RequestParam String email,
            @RequestParam(required = false) String contact,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) Integer salary,
            @RequestParam(required = false) MultipartFile photo,
            HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        String normalizedEmail = email.trim().toLowerCase();
        Teacher tc = teacherRepository.findByEmailIgnoreCase(normalizedEmail).orElseGet(Teacher::new);
        tc.setName(name.trim());
        tc.setAge(age);
        tc.setExperience(experience);
        tc.setDegree(degree);
        tc.setObjective(objective);
        tc.setSubject(subject);
        tc.setEmail(normalizedEmail);
        tc.setContact(contact);
        tc.setAddress(address);
        tc.setSalary(salary);

        if (joiningDate != null && !joiningDate.isBlank()) {
            try {
                tc.setJoiningDate(LocalDate.parse(joiningDate));
            } catch (Exception e) {
                try {
                    tc.setJoiningDate(LocalDate.parse(joiningDate, DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                } catch (Exception ignored) {}
            }
        }

        if (photo != null && !photo.isEmpty() && photo.getOriginalFilename() != null) {
            String fileName = Paths.get(photo.getOriginalFilename()).getFileName().toString();
            try {
                Path dir = Paths.get("src/main/webapp/TeacherPhotos");
                Files.createDirectories(dir);
                Files.write(dir.resolve(fileName), photo.getBytes());
                tc.setPhotoUrl(fileName);
            } catch (Exception e) {
                log.warn("Could not save teacher photo {}: {}", fileName, e.getMessage());
            }
        }

        tc = teacherRepository.save(tc);

        AppUser user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElseGet(AppUser::new);
        user.setEmail(normalizedEmail);
        user.setName(name.trim());
        user.setRole(UserRole.TEACHER);
        user.setApproved(true);
        if (user.getProvider() == null) user.setProvider("local");
        user.setPasswordHash(passwordEncoder.encode(password));
        userRepository.save(user);

        request.setAttribute("Confirm", tc);
        response.sendRedirect(request.getContextPath() + "/Admin/Dashboard.jsp");
    }

    @PostMapping("/DeleteTeacher")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteTeacher(@RequestParam Long id) {
        if (!teacherRepository.existsById(id)) {
            return ResponseEntity.ok(Map.of("success", false));
        }
        teacherRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @GetMapping("/GetStudentsAPI")
    @ResponseBody
    public ResponseEntity<List<Student>> getStudentsApi() {
        return ResponseEntity.ok(studentRepository.findAll());
    }

    @PostMapping("/DeleteStudent")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteStudent(@RequestParam Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.ok(Map.of("success", false));
        }
        studentRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @RequestMapping(value = "/ManageAppointments", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public ResponseEntity<List<Appointment>> manageAppointments() {
        return ResponseEntity.ok(appointmentRepository.findAll());
    }

    @PostMapping("/DeleteAppointment")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteAppointment(@RequestParam Long id) {
        return appointmentRepository.findById(id).map(appt -> {
            if (appt.getGoogleEventId() != null) {
                String orgEmail = appt.getOrganizerEmail() != null ? appt.getOrganizerEmail() : appt.getTeacherEmail();
                userRepository.findByEmailIgnoreCase(orgEmail)
                        .ifPresent(org -> googleCalendarService.deleteEvent(org, appt.getGoogleEventId()));
            }
            appointmentRepository.delete(appt);
            return ResponseEntity.<Map<String, Object>>ok(Map.of("success", true));
        }).orElseGet(() -> ResponseEntity.ok(Map.of("success", false)));
    }

    // ==================== TEACHER LEGACY ENDPOINTS ====================

    @GetMapping("/TeacherAppointment")
    @ResponseBody
    public ResponseEntity<?> teacherAppointments(HttpSession session, Authentication auth) {
        String email = resolveEmail(session, auth);
        if (email == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        List<Appointment> mine = appointmentRepository.findByTeacherEmailIgnoreCaseOrderByCreatedAtDesc(email);
        if (mine.isEmpty() && auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            return ResponseEntity.ok(appointmentRepository.findAll());
        }
        return ResponseEntity.ok(mine);
    }

    @PostMapping("/ScheduleAppointment")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> scheduleAppointment(
            @RequestParam("Aptmnt_Id") Long aptmntId,
            @RequestBody Map<String, String> body,
            HttpSession session,
            Authentication auth) {
        try {
            Instant scheduledDate = Instant.parse(body.get("scheduledDate"));
            Instant endInstant = (body.get("endDate") != null && !body.get("endDate").isBlank())
                    ? Instant.parse(body.get("endDate"))
                    : scheduledDate.plus(45, java.time.temporal.ChronoUnit.MINUTES);
            String actorEmail = resolveEmail(session, auth);

            return appointmentRepository.findById(aptmntId).map(appt -> {
                appt.setScheduledDate(scheduledDate);
                appt.setEndDate(endInstant);
                appt.setStatus("Scheduled");
                if (body.get("meetingType") != null && !body.get("meetingType").isBlank()) {
                    appt.setMeetingType(body.get("meetingType").trim().toUpperCase());
                }
                if (body.get("subjectName") != null && !body.get("subjectName").isBlank()) {
                    appt.setSubjectName(body.get("subjectName").trim());
                }
                if (body.get("department") != null && !body.get("department").isBlank()) {
                    appt.setDepartment(body.get("department").trim().toUpperCase());
                }

                AppUser organizer = (actorEmail != null ? userRepository.findByEmailIgnoreCase(actorEmail) : Optional.<AppUser>empty())
                        .or(() -> userRepository.findByEmailIgnoreCase(appt.getTeacherEmail()))
                        .orElse(null);

                if (organizer != null) {
                    appt.setOrganizerEmail(organizer.getEmail());
                }

                List<String> memberEmails = resolveMemberEmails(appt);

                GoogleCalendarService.CalendarMeetingResult meetResult =
                        googleCalendarService.createMeetEvent(organizer, appt, null, memberEmails);

                if (meetResult != null) {
                    appt.setGoogleEventId(meetResult.eventId());
                    appt.setMeetLink(meetResult.meetLink());
                    appt.setMeetSpaceName(meetResult.meetSpaceName());
                    appt.setMeetingCode(meetResult.meetingCode());
                    appt.setWorkspaceSubscriptionName(meetResult.workspaceSubscriptionName());
                }

                Appointment saved = appointmentRepository.save(appt);
                emailService.notifyMeetingScheduled(memberEmails, saved);

                Map<String, Object> res = new LinkedHashMap<>();
                res.put("success", true);
                res.put("scheduledDate", saved.getScheduledDate().toString());
                res.put("meetLink", saved.getMeetLink());
                res.put("meetSpaceName", saved.getMeetSpaceName());
                res.put("meetingCode", saved.getMeetingCode());
                res.put("notifiedCount", memberEmails.size());
                res.put("workspaceSubscriptionName", saved.getWorkspaceSubscriptionName());
                if (meetResult != null && meetResult.workspaceSubscriptionError() != null) {
                    res.put("workspaceSubscriptionError", meetResult.workspaceSubscriptionError());
                }
                res.put("message", saved.getMeetLink() != null
                        ? "Appointment scheduled, Google Meet created & members notified!"
                        : "Appointment scheduled & members notified!");
                return ResponseEntity.ok(res);
            }).orElseGet(() -> ResponseEntity.ok(Map.of("success", false, "message", "No appointment found with this ID.")));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }

    @GetMapping("/connect-google")
    public void connectGoogle(HttpServletRequest request, HttpServletResponse response, HttpSession session, Authentication auth)
            throws IOException {
        String email = resolveEmail(session, auth);
        if (email != null) {
            request.getSession(true).setAttribute("LINK_USER_EMAIL", email);
        }
        response.sendRedirect(request.getContextPath() + "/oauth2/authorization/google");
    }

    @PostMapping("/create-meeting")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createMeeting(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false, defaultValue = "") String description,
            @RequestParam(value = "studentEmail", required = false, defaultValue = "") String studentEmail,
            @RequestParam(value = "meetingType", required = false, defaultValue = "CLASS") String meetingType,
            @RequestParam(value = "subjectName", required = false, defaultValue = "") String subjectName,
            @RequestParam(value = "department", required = false, defaultValue = "ALL") String department,
            @RequestParam("startDateTime") String startDateTime,
            @RequestParam(value = "endDateTime", required = false, defaultValue = "") String endDateTime,
            @RequestParam(value = "timeZone", required = false, defaultValue = "Asia/Kolkata") String timeZone,
            HttpSession session,
            Authentication auth) {

        String actorEmail = resolveEmail(session, auth);
        if (actorEmail == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Unauthorized. Please log in."));
        }

        AppUser organizer = userRepository.findByEmailIgnoreCase(actorEmail).orElse(null);
        if (organizer == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Account not found."));
        }

        try {
            Instant startInstant = parseDateTimeInput(startDateTime, timeZone);
            Instant endInstant = (endDateTime != null && !endDateTime.isBlank())
                    ? parseDateTimeInput(endDateTime, timeZone)
                    : startInstant.plus(45, java.time.temporal.ChronoUnit.MINUTES);

            Appointment appt = new Appointment();
            appt.setTopic(title.trim());
            appt.setDescription(description.trim());
            appt.setTeacherEmail(organizer.getEmail());
            appt.setOrganizerEmail(organizer.getEmail());
            appt.setMeetingType(meetingType != null && !meetingType.isBlank() ? meetingType.trim().toUpperCase() : "CLASS");
            appt.setSubjectName(subjectName != null ? subjectName.trim() : "");
            appt.setDepartment(department != null && !department.isBlank() ? department.trim().toUpperCase() : "ALL");
            appt.setStudentEmail(!studentEmail.isBlank()
                    ? studentEmail.trim().toLowerCase()
                    : ("CLASS".equalsIgnoreCase(appt.getMeetingType()) ? "class-" + appt.getDepartment().toLowerCase() + "@connected.edu" : organizer.getEmail()));
            appt.setPreferredDate(startInstant);
            appt.setScheduledDate(startInstant);
            appt.setEndDate(endInstant);
            appt.setStatus("Scheduled");

            List<String> memberEmails = resolveMemberEmails(appt);

            boolean hasGoogle = organizer.getGoogleAccessToken() != null || organizer.getGoogleRefreshToken() != null;
            GoogleCalendarService.CalendarMeetingResult meetResult = hasGoogle
                    ? googleCalendarService.createMeetEvent(organizer, appt, timeZone, memberEmails)
                    : null;

            if (meetResult != null) {
                appt.setGoogleEventId(meetResult.eventId());
                appt.setMeetLink(meetResult.meetLink());
                appt.setMeetSpaceName(meetResult.meetSpaceName());
                appt.setMeetingCode(meetResult.meetingCode());
                appt.setWorkspaceSubscriptionName(meetResult.workspaceSubscriptionName());
            }

            Appointment saved = appointmentRepository.save(appt);
            emailService.notifyMeetingScheduled(memberEmails, saved);

            Map<String, Object> res = new LinkedHashMap<>();
            res.put("success", true);
            res.put("id", saved.getId());
            res.put("title", saved.getTopic());
            res.put("meetingType", saved.getMeetingType());
            res.put("subjectName", saved.getSubjectName());
            res.put("department", saved.getDepartment());
            res.put("meetLink", saved.getMeetLink());
            res.put("meetingCode", saved.getMeetingCode());
            res.put("meetSpaceName", saved.getMeetSpaceName());
            res.put("googleEventId", saved.getGoogleEventId());
            res.put("workspaceSubscriptionName", saved.getWorkspaceSubscriptionName());
            res.put("notifiedCount", memberEmails.size());
            if (!hasGoogle) {
                res.put("needsGoogleAuth", true);
                res.put("workspaceSubscriptionError", "Google account not connected; saved schedule and notified members without Meet link.");
            } else if (meetResult != null && meetResult.workspaceSubscriptionError() != null) {
                res.put("workspaceSubscriptionError", meetResult.workspaceSubscriptionError());
            }
            res.put("scheduledDate", saved.getScheduledDate().toString());
            res.put("message", saved.getMeetLink() != null
                    ? "Google Meet & Calendar event created and " + memberEmails.size() + " members notified!"
                    : "Class meeting scheduled and " + memberEmails.size() + " members notified (connect Google to auto-create Meet link).");
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Error creating meeting: " + e.getMessage()));
        }
    }

    private Instant parseDateTimeInput(String raw, String timeZone) {
        try {
            return Instant.parse(raw);
        } catch (Exception ignored) {}
        try {
            return java.time.OffsetDateTime.parse(raw).toInstant();
        } catch (Exception ignored) {}
        java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(raw);
        java.time.ZoneId zone = (timeZone != null && !timeZone.isBlank())
                ? java.time.ZoneId.of(timeZone)
                : java.time.ZoneId.of("Asia/Kolkata");
        return ldt.atZone(zone).toInstant();
    }

    @GetMapping("/Studentslist")
    public void studentsList(HttpServletRequest request, HttpServletResponse response, HttpSession session, Authentication auth)
            throws ServletException, IOException {
        if (resolveEmail(session, auth) == null) {
            response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
            return;
        }
        request.setAttribute("students", studentRepository.findAll());
        RequestDispatcher rd = request.getRequestDispatcher("/Teacher/Students.jsp");
        rd.forward(request, response);
    }

    // ==================== STUDENT LEGACY ENDPOINTS ====================

    @GetMapping("/StudentDashboardApi")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> studentDashboardApi(
            @RequestParam(required = false) String email,
            HttpSession session,
            Authentication auth) {
        String resolved = (email != null && !email.isBlank() && !"null".equals(email)) ? email : resolveEmail(session, auth);
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("teacher", teacherRepository.findAll());
        dto.put("appointment", resolved != null
                ? appointmentRepository.findByStudentEmailIgnoreCaseOrderByCreatedAtDesc(resolved)
                : List.of());
        return ResponseEntity.ok(dto);
    }

    @RequestMapping(value = "/AppointmentApi", method = {RequestMethod.GET, RequestMethod.POST})
    @ResponseBody
    public ResponseEntity<?> appointmentApi(HttpSession session, Authentication auth) {
        String email = resolveEmail(session, auth);
        if (email == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        String studentDept = studentRepository.findByEmailIgnoreCase(email)
                .map(Student::getDepartment)
                .orElse(null);

        List<Appointment> mine = appointmentRepository.findByStudentEmailIgnoreCaseOrderByCreatedAtDesc(email);
        List<Appointment> classMeetings = appointmentRepository.findByMeetingTypeIgnoreCaseOrderByScheduledDateDesc("CLASS")
                .stream()
                .filter(c -> c.getDepartment() == null || c.getDepartment().isBlank()
                        || "ALL".equalsIgnoreCase(c.getDepartment())
                        || (studentDept != null && studentDept.equalsIgnoreCase(c.getDepartment())))
                .toList();

        Map<Long, Appointment> merged = new LinkedHashMap<>();
        for (Appointment a : classMeetings) merged.put(a.getId(), a);
        for (Appointment a : mine) merged.put(a.getId(), a);
        return ResponseEntity.ok(new ArrayList<>(merged.values()));
    }

    @GetMapping("/TeacherSuggestServlet")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> suggestTeachers(@RequestParam(defaultValue = "") String query) {
        if (query.isBlank()) {
            return ResponseEntity.ok(List.of());
        }
        List<Teacher> matches = teacherRepository.findByNameContainingIgnoreCaseOrSubjectContainingIgnoreCase(query, query);
        List<Map<String, Object>> out = matches.stream()
                .map(t -> Map.<String, Object>of("id", t.getId(), "name", t.getName()))
                .toList();
        return ResponseEntity.ok(out);
    }

    @RequestMapping(value = {"/TeacherProfileServlet", "/Students/TeacherProfileServlet"}, method = {RequestMethod.GET, RequestMethod.POST})
    public void teacherProfileServlet(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String searchTeacher,
            HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        Optional<Teacher> teacherOpt = Optional.empty();
        if (id != null) {
            teacherOpt = teacherRepository.findById(id);
        } else if (searchTeacher != null && !searchTeacher.isBlank()) {
            List<Teacher> found = teacherRepository.findByNameContainingIgnoreCaseOrSubjectContainingIgnoreCase(searchTeacher, searchTeacher);
            if (!found.isEmpty()) {
                teacherOpt = Optional.of(found.get(0));
            }
        }

        if (teacherOpt.isPresent()) {
            request.setAttribute("teacherDetails", teacherOpt.get());
            request.getRequestDispatcher("/Students/SearchedTeacher.jsp").forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/Students/StudentDashboard.jsp?error=TeacherNotFound");
        }
    }

    @PostMapping("/Students/Message")
    public void studentMessage(
            @RequestParam("email") String teacherEmail,
            @RequestParam(value = "student_Email", required = false) String studentEmail,
            @RequestParam String topic,
            @RequestParam(value = "subjectName", required = false, defaultValue = "") String subjectName,
            @RequestParam(value = "preferredDate", required = false, defaultValue = "") String preferredDate,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session,
            Authentication auth) throws IOException {

        String dashboardPath = request.getContextPath() + "/Students/StudentDashboard.jsp";
        if (topic == null || topic.trim().isEmpty()) {
            response.sendRedirect(dashboardPath + "?status=failure&reason=empty");
            return;
        }

        String resolvedStudentEmail = (studentEmail != null && !studentEmail.isBlank() && !"null".equals(studentEmail))
                ? studentEmail.trim().toLowerCase()
                : resolveEmail(session, auth);

        if (resolvedStudentEmail == null) {
            response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
            return;
        }

        Appointment appt = new Appointment();
        appt.setTopic(topic.trim());
        appt.setStudentEmail(resolvedStudentEmail);
        appt.setTeacherEmail(teacherEmail.trim().toLowerCase());
        appt.setMeetingType("DOUBT");
        appt.setSubjectName(subjectName != null ? subjectName.trim() : "");
        if (preferredDate != null && !preferredDate.isBlank()) {
            try {
                appt.setPreferredDate(parseDateTimeInput(preferredDate, "Asia/Kolkata"));
            } catch (Exception ignored) {}
        }
        appt.setStatus("Pending");
        appointmentRepository.save(appt);

        response.sendRedirect(dashboardPath + "?status=success");
    }

    private List<String> resolveMemberEmails(Appointment appt) {
        Set<String> members = new LinkedHashSet<>();
        if (appt.getTeacherEmail() != null && appt.getTeacherEmail().contains("@")) {
            members.add(appt.getTeacherEmail().trim().toLowerCase());
        }
        if ("CLASS".equalsIgnoreCase(appt.getMeetingType())) {
            String dept = appt.getDepartment();
            List<Student> students = (dept != null && !dept.isBlank() && !"ALL".equalsIgnoreCase(dept))
                    ? studentRepository.findByStatusIgnoreCaseAndDepartmentIgnoreCase("Approved", dept.trim())
                    : studentRepository.findByStatusIgnoreCase("Approved");
            for (Student s : students) {
                if (s.getEmail() != null && s.getEmail().contains("@")) {
                    members.add(s.getEmail().trim().toLowerCase());
                }
            }
        }
        if (appt.getStudentEmail() != null && appt.getStudentEmail().contains("@")
                && !appt.getStudentEmail().startsWith("class-")) {
            members.add(appt.getStudentEmail().trim().toLowerCase());
        }
        return new ArrayList<>(members);
    }

    @GetMapping("/Profile")
    public void studentProfile(HttpServletRequest request, HttpServletResponse response, HttpSession session, Authentication auth)
            throws ServletException, IOException {
        String email = resolveEmail(session, auth);
        if (email == null) {
            response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
            return;
        }
        Student student = studentRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Student s = new Student();
            s.setEmail(email);
            s.setName(email);
            s.setStatus("Pending");
            return studentRepository.save(s);
        });
        request.setAttribute("detail", student);
        request.getRequestDispatcher("/Students/Profile.jsp").forward(request, response);
    }

    // ==================== HELPERS ====================

    private void authenticateSessionAndCookie(AppUser user, HttpServletRequest request, HttpServletResponse response) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        session.setAttribute("UserEmail", user.getEmail());
        session.setAttribute("UserRole", user.getRole().name());

        String jwt = jwtService.generateToken(user);
        ResponseCookie cookie = ResponseCookie.from("CONNECTED_JWT", jwt)
                .httpOnly(true).path("/").maxAge(86400).sameSite("Lax").build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String resolveEmail(HttpSession session, Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }
        if (session != null) {
            Object ue = session.getAttribute("UserEmail");
            if (ue instanceof String s && !s.isBlank()) return s;
            Object u = session.getAttribute("User");
            if (u instanceof String s && !s.isBlank()) return s;
            if (u instanceof Teacher t) return t.getEmail();
            if (u instanceof Student st) return st.getEmail();
            if (u instanceof AppUser au) return au.getEmail();
        }
        return null;
    }
}
