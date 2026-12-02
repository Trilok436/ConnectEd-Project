package com.connected.security;

import com.connected.model.AppUser;
import com.connected.model.Student;
import com.connected.model.Teacher;
import com.connected.model.UserRole;
import com.connected.repository.AppUserRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Ensures legacy JSP session attributes ("User", "UserEmail", "UserRole") stay populated
 * whenever a user is authenticated via JWT cookie, Bearer token, or OAuth2/form session.
 */
@Component
public class SessionHydrationFilter extends OncePerRequestFilter {

    private final AppUserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    public SessionHydrationFilter(
            AppUserRepository userRepository,
            TeacherRepository teacherRepository,
            StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String uri = request.getRequestURI();

        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)
                && isJspOrPageRequest(uri)) {
            String email = auth.getName();
            Optional<AppUser> userOpt = userRepository.findByEmailIgnoreCase(email);
            if (userOpt.isPresent()) {
                AppUser user = userOpt.get();
                HttpSession session = request.getSession(true);
                session.setAttribute("UserEmail", user.getEmail());
                session.setAttribute("UserRole", user.getRole().name());

                if (uri.startsWith("/Teacher/") || "/Studentslist".equals(uri)) {
                    if (!(session.getAttribute("User") instanceof Teacher)) {
                        Teacher teacher = teacherRepository.findByEmailIgnoreCase(user.getEmail()).orElseGet(() -> {
                            Teacher fallback = new Teacher();
                            fallback.setName(user.getName());
                            fallback.setEmail(user.getEmail());
                            return fallback;
                        });
                        session.setAttribute("User", teacher);
                    }
                } else if (uri.startsWith("/Students/") && !uri.endsWith("/RegisterationPage.jsp")) {
                    if (uri.endsWith("/Status.jsp")) {
                        if (!(session.getAttribute("User") instanceof Student)) {
                            Student st = studentRepository.findByEmailIgnoreCase(user.getEmail()).orElseGet(() -> {
                                Student s = new Student();
                                s.setName(user.getName());
                                s.setEmail(user.getEmail());
                                s.setStatus(user.isApproved() ? "Approved" : "Pending");
                                return s;
                            });
                            session.setAttribute("User", st);
                        }
                    } else if (!(session.getAttribute("User") instanceof String)) {
                        session.setAttribute("User", user.getEmail());
                    }
                } else if (uri.startsWith("/Admin/")) {
                    if (!(session.getAttribute("User") instanceof AppUser)) {
                        session.setAttribute("User", user);
                    }
                } else if (session.getAttribute("User") == null) {
                    if (user.getRole() == UserRole.TEACHER) {
                        session.setAttribute("User", teacherRepository.findByEmailIgnoreCase(user.getEmail()).orElse(null));
                    } else if (user.getRole() == UserRole.ADMIN) {
                        session.setAttribute("User", user);
                    } else {
                        session.setAttribute("User", user.getEmail());
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isJspOrPageRequest(String uri) {
        return uri != null && (uri.endsWith(".jsp") || "/Studentslist".equals(uri) || "/Profile".equals(uri));
    }
}
