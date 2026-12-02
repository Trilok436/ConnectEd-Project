package com.connected.security;

import com.connected.model.AppUser;
import com.connected.model.Student;
import com.connected.model.Teacher;
import com.connected.model.UserRole;
import com.connected.repository.AppUserRepository;
import com.connected.repository.StudentRepository;
import com.connected.repository.TeacherRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);

    private final AppUserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final JwtService jwtService;
    private final String adminEmail;

    public OAuth2AuthenticationSuccessHandler(
            AppUserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            OAuth2AuthorizedClientService authorizedClientService,
            JwtService jwtService,
            @Value("${app.admin.email:}") String adminEmail) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.authorizedClientService = authorizedClientService;
        this.jwtService = jwtService;
        this.adminEmail = adminEmail;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauthUser = oauthToken.getPrincipal();

        String email = oauthUser.getAttribute("email");
        if (email == null || email.isBlank()) {
            getRedirectStrategy().sendRedirect(request, response,
                    "/UniversalLogin.jsp?error=" + URLEncoder.encode("Google account did not return an email address.", StandardCharsets.UTF_8));
            return;
        }
        String normalizedEmail = email.trim().toLowerCase();
        String name = oauthUser.getAttribute("name");
        String picture = oauthUser.getAttribute("picture");
        String sub = oauthUser.getAttribute("sub");

        OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                oauthToken.getAuthorizedClientRegistrationId(),
                oauthToken.getName()
        );

        HttpSession existingSession = request.getSession(false);
        String linkTargetEmail = existingSession != null ? (String) existingSession.getAttribute("LINK_USER_EMAIL") : null;
        if (existingSession != null) {
            existingSession.removeAttribute("LINK_USER_EMAIL");
        }

        AppUser user;
        if (linkTargetEmail != null && !linkTargetEmail.isBlank()) {
            user = userRepository.findByEmailIgnoreCase(linkTargetEmail).orElse(null);
            if (user == null) {
                linkTargetEmail = null;
            }
        } else {
            user = null;
        }

        if (user == null) {
            user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElseGet(() -> {
            AppUser newUser = new AppUser();
            newUser.setEmail(normalizedEmail);
            newUser.setName(name != null ? name : normalizedEmail);
            newUser.setProvider("google");
            newUser.setProviderId(sub);
            boolean explicitAdmin = adminEmail != null && !adminEmail.isBlank() && adminEmail.equalsIgnoreCase(normalizedEmail);
            if (explicitAdmin) {
                newUser.setRole(UserRole.ADMIN);
                newUser.setApproved(true);
            } else if (teacherRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
                newUser.setRole(UserRole.TEACHER);
                newUser.setApproved(true);
            } else if (userRepository.count() == 0) {
                newUser.setRole(UserRole.ADMIN);
                newUser.setApproved(true);
            } else {
                newUser.setRole(UserRole.STUDENT);
                Student st = studentRepository.findByEmailIgnoreCase(normalizedEmail).orElseGet(() -> {
                    Student created = new Student();
                    created.setEmail(normalizedEmail);
                    created.setName(name != null ? name : normalizedEmail);
                    created.setStatus("Pending");
                    return studentRepository.save(created);
                });
                newUser.setApproved("Approved".equalsIgnoreCase(st.getStatus()));
            }
            return newUser;
        });
        }

        if (linkTargetEmail == null) {
            user.setName(name != null ? name : user.getName());
            user.setPictureUrl(picture);
            user.setProvider("google");
            user.setProviderId(sub);
        }

        if (client != null && client.getAccessToken() != null) {
            user.setGoogleAccessToken(client.getAccessToken().getTokenValue());
            user.setTokenExpiresAt(client.getAccessToken().getExpiresAt());
            if (client.getRefreshToken() != null) {
                user.setGoogleRefreshToken(client.getRefreshToken().getTokenValue());
            }
        }

        user = userRepository.save(user);

        // Sync role-granted Spring Security context + legacy ConnectEd HttpSession attributes
        UsernamePasswordAuthenticationToken roleAuth = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(roleAuth);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        session.setAttribute("UserEmail", user.getEmail());
        session.setAttribute("UserRole", user.getRole().name());

        String targetUrl;
        if (user.getRole() == UserRole.ADMIN) {
            session.setAttribute("User", user);
            targetUrl = "/Admin/Dashboard.jsp";
        } else if (user.getRole() == UserRole.TEACHER) {
            AppUser finalUser = user;
            Teacher teacher = teacherRepository.findByEmailIgnoreCase(user.getEmail()).orElseGet(() -> {
                Teacher t = new Teacher();
                t.setEmail(finalUser.getEmail());
                t.setName(finalUser.getName());
                return teacherRepository.save(t);
            });
            session.setAttribute("User", teacher);
            targetUrl = "/Teacher/TeacherDashBoard.jsp";
        } else {
            AppUser finalUser = user;
            Student student = studentRepository.findByEmailIgnoreCase(user.getEmail()).orElseGet(() -> {
                Student s = new Student();
                s.setEmail(finalUser.getEmail());
                s.setName(finalUser.getName());
                s.setStatus(finalUser.isApproved() ? "Approved" : "Pending");
                return studentRepository.save(s);
            });
            boolean approved = user.isApproved() || "Approved".equalsIgnoreCase(student.getStatus());
            if (approved) {
                if (!user.isApproved()) {
                    user.setApproved(true);
                    userRepository.save(user);
                }
                session.setAttribute("User", user.getEmail());
                targetUrl = "/Students/StudentDashboard.jsp";
            } else {
                session.setAttribute("User", student);
                targetUrl = "/Students/Status.jsp";
            }
        }

        String jwt = jwtService.generateToken(user);
        ResponseCookie jwtCookie = ResponseCookie.from("CONNECTED_JWT", jwt)
                .httpOnly(true)
                .path("/")
                .maxAge(86400)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());

        clearAuthenticationAttributes(request);
        log.info("OAuth2 login succeeded for {} (role={}), redirecting to {}", user.getEmail(), user.getRole(), targetUrl);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
