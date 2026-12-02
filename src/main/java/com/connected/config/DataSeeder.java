package com.connected.config;

import com.connected.model.*;
import com.connected.repository.AppUserRepository;
import com.connected.repository.AppointmentRepository;
import com.connected.repository.ClassSubjectRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Seeds ConnectEd sample data (all 6 teachers matching TeacherPhotos/*.jpg, sample students,
 * local admin, and sample appointments). Passwords follow <FirstName>@123.
 * Checks by photoUrl/email so user-updated emails won't be duplicated on restart.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final AppUserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final ClassSubjectRepository classSubjectRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            TeacherRepository teacherRepository,
            StudentRepository studentRepository,
            AppUserRepository userRepository,
            AppointmentRepository appointmentRepository,
            ClassSubjectRepository classSubjectRepository,
            PasswordEncoder passwordEncoder) {
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.classSubjectRepository = classSubjectRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        log.info("Database counts before seed -> teachers={}, students={}, users={}, appointments={}",
                teacherRepository.count(), studentRepository.count(), userRepository.count(), appointmentRepository.count());

        seedAdminIfNeeded();
        seedTeachers();
        seedStudents();
        ensureAppUsersForExistingProfiles();
        seedSubjectsIfEmpty();
        seedAppointmentsIfFew();

        log.info("Database counts after seed  -> teachers={}, students={}, users={}, appointments={}",
                teacherRepository.count(), studentRepository.count(), userRepository.count(), appointmentRepository.count());
    }

    private void seedAdminIfNeeded() {
        boolean hasPasswordAdmin = userRepository.findAll().stream()
                .anyMatch(u -> u.getRole() == UserRole.ADMIN && u.getPasswordHash() != null);
        if (!hasPasswordAdmin && userRepository.findByEmailIgnoreCase("admin@connected.edu").isEmpty()) {
            AppUser admin = new AppUser();
            admin.setName("Admin");
            admin.setEmail("admin@connected.edu");
            admin.setRole(UserRole.ADMIN);
            admin.setProvider("local");
            admin.setApproved(true);
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            userRepository.save(admin);
            log.info("Seeded local admin: admin@connected.edu / Admin@123");
        }
    }

    private void seedTeachers() {
        List<Teacher> existing = teacherRepository.findAll();
        Set<String> existingPhotos = existing.stream()
                .map(Teacher::getPhotoUrl)
                .filter(p -> p != null && !p.isBlank())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        List<TeacherSeed> seeds = List.of(
                new TeacherSeed("Arjun Mehta", "arjun@connected.edu", "Arjun@123", 34, "8",
                        "M.Tech Computer Science", LocalDate.of(2020, 7, 15),
                        "Data Structures & Algorithms", "9876543210", "Arjun.jpg",
                        "Block A, Tech Campus, Jaipur", 75000,
                        "Helping students master problem-solving, DSA, and system design."),
                new TeacherSeed("Priya Sharma", "priya@connected.edu", "Priya@123", 31, "6",
                        "M.Sc Mathematics", LocalDate.of(2021, 8, 1),
                        "Applied Mathematics", "9876543211", "Priya.jpg",
                        "Block B, Academic Wing, Jaipur", 68000,
                        "Making calculus, linear algebra, and discrete math intuitive."),
                new TeacherSeed("Radhika Iyer", "radhika@connected.edu", "Radhika@123", 36, "10",
                        "Ph.D. Artificial Intelligence", LocalDate.of(2019, 1, 10),
                        "Machine Learning & AI", "9876543212", "Radhika.jpg",
                        "AI Research Lab, Jaipur", 85000,
                        "Guiding students in ML models, Python, and research projects."),
                new TeacherSeed("Rohit Verma", "rohit@connected.edu", "Rohit@123", 33, "7",
                        "M.Tech Software Engineering", LocalDate.of(2020, 11, 20),
                        "Java & Spring Boot", "9876543213", "Rohit.jpg",
                        "Block C, Engineering Hub, Jaipur", 72000,
                        "Building production-ready backend APIs and cloud architectures."),
                new TeacherSeed("Sneha Nair", "sneha@connected.edu", "Sneha@123", 29, "5",
                        "M.Tech Information Security", LocalDate.of(2022, 6, 5),
                        "Database & Cloud Systems", "9876543214", "Sneha.jpg",
                        "Block A, Tech Campus, Jaipur", 65000,
                        "Mentoring students in PostgreSQL, distributed DBs, and security."),
                new TeacherSeed("Vivek Kulkarni", "vivek@connected.edu", "Vivek@123", 38, "12",
                        "Ph.D. Computer Networks", LocalDate.of(2018, 3, 12),
                        "Operating Systems & Networks", "9876543215", "Vivek.jpg",
                        "Systems Wing, Jaipur", 88000,
                        "Deep dives into OS internals, concurrency, and networking.")
        );

        for (TeacherSeed s : seeds) {
            if (existingPhotos.contains(s.photoUrl().toLowerCase())
                    || teacherRepository.findByEmailIgnoreCase(s.email()).isPresent()) {
                continue;
            }
            Teacher t = new Teacher();
            t.setName(s.name());
            t.setEmail(s.email());
            t.setAge(s.age());
            t.setExperience(s.experience());
            t.setDegree(s.degree());
            t.setJoiningDate(s.joiningDate());
            t.setSubject(s.subject());
            t.setContact(s.contact());
            t.setPhotoUrl(s.photoUrl());
            t.setAddress(s.address());
            t.setSalary(s.salary());
            t.setObjective(s.objective());
            teacherRepository.save(t);

            ensureAppUser(s.name(), s.email(), UserRole.TEACHER, true, s.password());
            log.info("Seeded teacher {} ({}) with photo {}", s.name(), s.email(), s.photoUrl());
        }
    }

    private void seedStudents() {
        List<StudentSeed> seeds = List.of(
                new StudentSeed("Aarav Patel", "aarav@connected.edu", "Aarav@123", "9811110001",
                        "CSE", "B.Tech", 3, 20, "Hostel 2, Jaipur", "Approved"),
                new StudentSeed("Ananya Gupta", "ananya@connected.edu", "Ananya@123", "9811110002",
                        "ECE", "B.Tech", 2, 19, "Civil Lines, Jaipur", "Approved"),
                new StudentSeed("Rohan Das", "rohan@connected.edu", "Rohan@123", "9811110003",
                        "CSE", "B.Tech", 1, 18, "Malviya Nagar, Jaipur", "Pending"),
                new StudentSeed("Kavya Joshi", "kavya@connected.edu", "Kavya@123", "9811110004",
                        "IT", "B.Sc", 2, 19, "Vaishali Nagar, Jaipur", "Pending")
        );

        if (studentRepository.count() >= 4) {
            return;
        }

        for (StudentSeed s : seeds) {
            if (studentRepository.findByEmailIgnoreCase(s.email()).isPresent()) {
                continue;
            }
            Student st = new Student();
            st.setName(s.name());
            st.setEmail(s.email());
            st.setContact(s.contact());
            st.setDepartment(s.department());
            st.setCourse(s.course());
            st.setStudyYear(s.studyYear());
            st.setAge(s.age());
            st.setAddress(s.address());
            st.setStatus(s.status());
            studentRepository.save(st);

            ensureAppUser(s.name(), s.email(), UserRole.STUDENT, "Approved".equalsIgnoreCase(s.status()), s.password());
            log.info("Seeded student {} ({})", s.name(), s.email());
        }
    }

    private void ensureAppUsersForExistingProfiles() {
        for (Teacher t : teacherRepository.findAll()) {
            if (t.getEmail() != null && !t.getEmail().isBlank()) {
                String defaultPwd = firstNamePassword(t.getName());
                ensureAppUser(t.getName(), t.getEmail(), UserRole.TEACHER, true, defaultPwd);
            }
        }
        for (Student s : studentRepository.findAll()) {
            if (s.getEmail() != null && !s.getEmail().isBlank()) {
                String defaultPwd = firstNamePassword(s.getName());
                ensureAppUser(s.getName(), s.getEmail(), UserRole.STUDENT,
                        "Approved".equalsIgnoreCase(s.getStatus()), defaultPwd);
            }
        }
    }

    private void ensureAppUser(String name, String email, UserRole role, boolean approved, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        userRepository.findByEmailIgnoreCase(normalizedEmail).ifPresentOrElse(existing -> {
            if (existing.getPasswordHash() == null && "local".equalsIgnoreCase(existing.getProvider())) {
                existing.setPasswordHash(passwordEncoder.encode(rawPassword));
                userRepository.save(existing);
            }
        }, () -> {
            AppUser user = new AppUser();
            user.setName(name != null && !name.isBlank() ? name : normalizedEmail);
            user.setEmail(normalizedEmail);
            user.setRole(role);
            user.setProvider("local");
            user.setApproved(approved);
            user.setPasswordHash(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
        });
    }

    private String firstNamePassword(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "User@123";
        }
        String first = fullName.trim().split("\\s+")[0];
        return first + "@123";
    }

    private void seedSubjectsIfEmpty() {
        if (classSubjectRepository.count() > 0) {
            return;
        }
        List<Teacher> teachers = teacherRepository.findAll();
        if (teachers.isEmpty()) {
            return;
        }
        String[][] defaults = {
                {"CS301", "Data Structures & Algorithms", "CSE", "B.Tech", "3", "Trees, graphs, dynamic programming, and complexity."},
                {"MA201", "Applied Mathematics", "ECE", "B.Tech", "2", "Linear algebra, probability, and differential equations."},
                {"AI401", "Machine Learning & AI", "CSE", "B.Tech", "4", "Supervised learning, neural networks, and model evaluation."},
                {"SE302", "Java & Spring Boot", "CSE", "B.Tech", "3", "Enterprise REST APIs, OAuth2, JPA, and cloud integration."},
                {"DB305", "Database & Cloud Systems", "IT", "B.Sc", "2", "Relational modeling, PostgreSQL, indexing, and cloud messaging."},
                {"OS304", "Operating Systems & Networks", "CSE", "B.Tech", "3", "Processes, scheduling, memory management, and TCP/IP."}
        };
        for (int i = 0; i < defaults.length; i++) {
            Teacher t = teachers.get(i % teachers.size());
            ClassSubject sub = new ClassSubject();
            sub.setCode(defaults[i][0]);
            sub.setName(defaults[i][1]);
            sub.setDepartment(defaults[i][2]);
            sub.setCourse(defaults[i][3]);
            sub.setStudyYear(Integer.parseInt(defaults[i][4]));
            sub.setDescription(defaults[i][5]);
            sub.setTeacherEmail(t.getEmail());
            sub.setTeacherName(t.getName());
            classSubjectRepository.save(sub);
        }
        log.info("Seeded {} class subjects.", defaults.length);
    }

    private void seedAppointmentsIfFew() {
        if (appointmentRepository.count() >= 4) {
            return;
        }
        List<Teacher> teachers = teacherRepository.findAll();
        List<Student> students = studentRepository.findAll();
        if (teachers.isEmpty() || students.isEmpty()) {
            return;
        }

        String s1 = students.get(0).getEmail();
        String t1 = teachers.get(0).getEmail();
        String t2 = teachers.size() > 1 ? teachers.get(1).getEmail() : t1;

        Appointment a1 = new Appointment();
        a1.setTopic("Dynamic Programming & Graph Doubt Clearing");
        a1.setStudentEmail(s1);
        a1.setTeacherEmail(t1);
        a1.setPreferredDate(Instant.now().plus(1, ChronoUnit.DAYS));
        a1.setStatus("Pending");

        Appointment a2 = new Appointment();
        a2.setTopic("Spring Boot OAuth2 Architecture Review");
        a2.setStudentEmail(s1);
        a2.setTeacherEmail(t2);
        a2.setPreferredDate(Instant.now().plus(2, ChronoUnit.DAYS));
        a2.setStatus("Scheduled");
        a2.setScheduledDate(Instant.now().plus(2, ChronoUnit.DAYS));

        appointmentRepository.saveAll(List.of(a1, a2));
        log.info("Seeded sample appointments.");
    }

    private record TeacherSeed(
            String name, String email, String password, Integer age, String experience,
            String degree, LocalDate joiningDate, String subject, String contact,
            String photoUrl, String address, Integer salary, String objective) {}

    private record StudentSeed(
            String name, String email, String password, String contact,
            String department, String course, Integer studyYear, Integer age,
            String address, String status) {}
}
