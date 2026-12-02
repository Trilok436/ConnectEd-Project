package com.connected.scheduler;

import com.connected.model.AppUser;
import com.connected.repository.AppUserRepository;
import com.connected.service.GoogleAuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Proactively refreshes Google OAuth2 access tokens before their 60-minute expiry.
 */
@Component
public class TokenRefreshScheduler {

    private static final Logger log = LoggerFactory.getLogger(TokenRefreshScheduler.class);

    private final AppUserRepository userRepository;
    private final GoogleAuthService googleAuthService;

    public TokenRefreshScheduler(AppUserRepository userRepository, GoogleAuthService googleAuthService) {
        this.userRepository = userRepository;
        this.googleAuthService = googleAuthService;
    }

    @Scheduled(fixedRate = 45 * 60 * 1000)
    public void refreshExpiringTokens() {
        List<AppUser> usersWithRefresh = userRepository.findByGoogleRefreshTokenIsNotNull();
        Instant threshold = Instant.now().plusSeconds(15 * 60);

        for (AppUser user : usersWithRefresh) {
            if (user.getTokenExpiresAt() == null || user.getTokenExpiresAt().isBefore(threshold)) {
                try {
                    googleAuthService.getValidAccessTokenForUser(user);
                } catch (Exception e) {
                    log.warn("Could not proactively refresh token for {}: {}", user.getEmail(), e.getMessage());
                }
            }
        }
    }
}
