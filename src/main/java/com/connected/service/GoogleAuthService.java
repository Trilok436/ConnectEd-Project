package com.connected.service;

import com.connected.model.AppUser;
import com.connected.repository.AppUserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleRefreshTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;

/**
 * Centralized Google OAuth 2.0 access/refresh token manager adapted from ApiCreation.
 */
@Service
public class GoogleAuthService {

    private static final Logger log = LoggerFactory.getLogger(GoogleAuthService.class);

    private final String clientId;
    private final String clientSecret;
    private final OAuth2AuthorizedClientManager authorizedClientManager;
    private final AppUserRepository userRepository;

    public GoogleAuthService(
            @Value("${spring.security.oauth2.client.registration.google.client-id}") String clientId,
            @Value("${spring.security.oauth2.client.registration.google.client-secret}") String clientSecret,
            OAuth2AuthorizedClientManager authorizedClientManager,
            AppUserRepository userRepository) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.authorizedClientManager = authorizedClientManager;
        this.userRepository = userRepository;
    }

    /**
     * Gets a valid access token for an active OAuth2AuthenticationToken session.
     */
    public String getValidAccessToken(OAuth2AuthenticationToken authentication) {
        OAuth2AuthorizeRequest request = OAuth2AuthorizeRequest.withClientRegistrationId("google")
                .principal(authentication)
                .build();

        OAuth2AuthorizedClient client = authorizedClientManager.authorize(request);
        if (client == null || client.getAccessToken() == null) {
            throw new IllegalStateException("Google OAuth2 token missing or invalid. Please sign in with Google again.");
        }
        return client.getAccessToken().getTokenValue();
    }

    /**
     * Gets a valid access token for a persisted AppUser, refreshing via stored refresh_token if expired or near expiry.
     */
    public String getValidAccessTokenForUser(AppUser user) throws IOException {
        if (user == null) {
            throw new IllegalArgumentException("User is required to resolve Google access token.");
        }

        boolean needsRefresh = user.getGoogleAccessToken() == null
                || user.getGoogleAccessToken().isBlank()
                || user.getTokenExpiresAt() == null
                || user.getTokenExpiresAt().isBefore(Instant.now().plusSeconds(120));

        if (!needsRefresh) {
            return user.getGoogleAccessToken();
        }

        if (user.getGoogleRefreshToken() != null && !user.getGoogleRefreshToken().isBlank()) {
            GoogleTokenResponse refreshed = refreshToken(user.getGoogleRefreshToken());
            user.setGoogleAccessToken(refreshed.getAccessToken());
            long expiresIn = refreshed.getExpiresInSeconds() != null ? refreshed.getExpiresInSeconds() : 3600L;
            user.setTokenExpiresAt(Instant.now().plusSeconds(expiresIn));
            userRepository.save(user);
            log.info("Refreshed Google OAuth2 access token for {}", user.getEmail());
            return refreshed.getAccessToken();
        }

        if (user.getGoogleAccessToken() != null && !user.getGoogleAccessToken().isBlank()) {
            return user.getGoogleAccessToken();
        }

        throw new IllegalStateException("No Google OAuth2 access or refresh token stored for " + user.getEmail());
    }

    /**
     * Fetches a fresh access token directly from Google's token endpoint using a stored refresh token.
     */
    public String getAccessTokenFromRefreshToken(String refreshToken) throws IOException {
        return refreshToken(refreshToken).getAccessToken();
    }

    private GoogleTokenResponse refreshToken(String refreshToken) throws IOException {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token is missing.");
        }
        return new GoogleRefreshTokenRequest(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                refreshToken,
                clientId,
                clientSecret
        ).execute();
    }
}
