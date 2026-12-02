package com.connected.security;

import com.connected.model.AppUser;
import com.connected.model.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "ConnectEdTestJwtSecretKeyMinimum32CharactersLong!",
            3600000L
    );

    @Test
    void generatesAndValidatesJwtToken() {
        AppUser user = new AppUser();
        user.setId(42L);
        user.setEmail("student@example.com");
        user.setName("Test Student");
        user.setRole(UserRole.STUDENT);
        user.setApproved(true);

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("student@example.com", jwtService.extractEmail(token));
        assertEquals("STUDENT", jwtService.extractRole(token));
    }

    @Test
    void rejectsTamperedToken() {
        assertFalse(jwtService.isTokenValid("invalid.jwt.token"));
    }
}
