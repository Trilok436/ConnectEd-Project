package com.connected.controller;

import com.connected.model.AppUser;
import com.connected.model.Student;
import com.connected.model.UserRole;
import com.connected.repository.AppUserRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import com.connected.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String adminEmail;

    public AuthController(
            AppUserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.admin.email:}") String adminEmail) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.adminEmail = adminEmail;
    }

    @GetMapping("/me")
    public ResponseEntity<?> currentUser(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        String email = authentication.getName();
        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            String oauthEmail = oauthToken.getPrincipal().getAttribute("email");
            if (oauthEmail != null) {
                email = oauthEmail;
            }
        }
        return userRepository.findByEmailIgnoreCase(email)
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(toUserResponse(user)))
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("error", "User account not found")));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Map<String, Object> body, HttpServletResponse response) {
        String email = stringVal(body.get("email")).toLowerCase();
        String password = stringVal(body.get("password"));
        String name = stringVal(body.get("name"));

        if (email.isBlank() || password.length() < 6 || name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Name, valid email, and password (min 6 chars) are required."));
        }
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "An account with this email already exists."));
        }

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setName(name);
        user.setProvider("local");
        user.setPasswordHash(passwordEncoder.encode(password));

        boolean isBootstrapAdmin = (adminEmail != null && !adminEmail.isBlank() && adminEmail.equalsIgnoreCase(email))
                || userRepository.count() == 0;
        if (isBootstrapAdmin) {
            user.setRole(UserRole.ADMIN);
            user.setApproved(true);
        } else if (teacherRepository.findByEmailIgnoreCase(email).isPresent()) {
            user.setRole(UserRole.TEACHER);
            user.setApproved(true);
        } else {
            user.setRole(UserRole.STUDENT);
            user.setApproved(false);

            Student st = studentRepository.findByEmailIgnoreCase(email).orElseGet(Student::new);
            st.setEmail(email);
            st.setName(name);
            st.setContact(stringVal(body.get("contact")));
            st.setDepartment(stringVal(body.get("department")));
            st.setCourse(stringVal(body.get("course")));
            st.setAddress(stringVal(body.get("address")));
            if (body.get("studyYear") != null && !body.get("studyYear").toString().isBlank()) {
                st.setStudyYear(Integer.parseInt(body.get("studyYear").toString()));
            }
            if (body.get("age") != null && !body.get("age").toString().isBlank()) {
                st.setAge(Integer.parseInt(body.get("age").toString()));
            }
            st.setStatus("Pending");
            studentRepository.save(st);
        }

        user = userRepository.save(user);
        String jwt = jwtService.generateToken(user);
        addJwtCookie(response, jwt, 86400);

        return ResponseEntity.ok(Map.of(
                "token", jwt,
                "user", toUserResponse(user)
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginWithPassword(@RequestBody Map<String, String> body, HttpServletResponse response) {
        String email = stringVal(body.get("email")).toLowerCase();
        String password = stringVal(body.get("password"));

        if (email.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email and password are required."));
        }

        return userRepository.findByEmailIgnoreCase(email)
                .<ResponseEntity<?>>map(user -> {
                    if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
                        return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password. If you signed up with Google, use Sign in with Google."));
                    }
                    String jwt = jwtService.generateToken(user);
                    addJwtCookie(response, jwt, 86400);
                    return ResponseEntity.ok(Map.of(
                            "token", jwt,
                            "user", toUserResponse(user)
                    ));
                })
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("error", "Invalid email or password.")));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request, HttpServletResponse response) {
        addJwtCookie(response, "", 0);
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    private void addJwtCookie(HttpServletResponse response, String value, long maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from("CONNECTED_JWT", value)
                .httpOnly(true)
                .path("/")
                .maxAge(maxAgeSeconds)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private Map<String, Object> toUserResponse(AppUser user) {
        return Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "name", user.getName(),
                "role", user.getRole().name(),
                "approved", user.isApproved(),
                "googleConnected", user.getGoogleAccessToken() != null || user.getGoogleRefreshToken() != null,
                "pictureUrl", user.getPictureUrl() != null ? user.getPictureUrl() : ""
        );
    }

    private String stringVal(Object val) {
        return val != null ? val.toString().trim() : "";
    }
}
