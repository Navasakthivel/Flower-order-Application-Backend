package com.weddingflowers.controller;

import com.weddingflowers.model.*;
import com.weddingflowers.service.AuthService;
import com.weddingflowers.security.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    private static final Duration COOKIE_MAX_AGE = Duration.ofHours(48);

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        Map<String, Object> result = authService.login(request);

        // If this is a customer login, set HTTP-only cookie for access token
        @SuppressWarnings("unchecked")
        Map<String, Object> user = (Map<String, Object>) result.get("user");
        if ("CUSTOMER".equals(user.get("role"))) {
            String token = (String) result.get("token");
            setAccessTokenCookie(response, token, COOKIE_MAX_AGE);
        }

        return result;
    }

    /**
     * Refresh access token using refresh token.
     * Only for CUSTOMER role.
     */
    @PostMapping("/refresh")
    public Map<String, Object> refreshToken(@RequestBody RefreshTokenRequest request, HttpServletResponse response) {
        Map<String, Object> result = authService.refreshToken(request.getRefreshToken());

        // Set new access token cookie
        String token = (String) result.get("token");
        setAccessTokenCookie(response, token, COOKIE_MAX_AGE);

        return result;
    }

    /**
     * Logout endpoint - clears cookies and revokes refresh token.
     */
    @PostMapping("/logout")
    public String logout(@RequestHeader(value = "Authorization", required = false) String token,
            HttpServletResponse response) {
        if (token != null && token.startsWith("Bearer ")) {
            Long userId = jwtUtil.extractClaim(token.substring(7), claims -> claims.get("userId", Long.class));
            authService.logout(userId);
        }

        // Clear the access token cookie
        setAccessTokenCookie(response, "", Duration.ZERO);

        return "Logged out successfully";
    }

    /**
     * Helper method to set access token cookie with proper attributes.
     */
    private void setAccessTokenCookie(HttpServletResponse response, String token, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from("accessToken", token)
                .httpOnly(true)
                .secure(false) // Set to true in production with HTTPS
                .path("/")
                .maxAge(maxAge)
                .sameSite("Lax") // Required for cross-origin cookies
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    @PatchMapping("/change-password")
    public String changePassword(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody ChangePasswordRequest request) {

        Long userId = jwtUtil.extractClaim(token.substring(7), claims -> claims.get("userId", Long.class));
        authService.changePassword(userId, request);
        return "Password changed successfully";
    }

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String token,
            @CookieValue(value = "accessToken", required = false) String cookieToken) {

        String jwt = null;
        if (token != null && token.startsWith("Bearer ")) {
            jwt = token.substring(7);
        } else if (cookieToken != null && !cookieToken.isEmpty()) {
            jwt = cookieToken;
        }

        if (jwt == null) {
            throw new RuntimeException("No authentication token provided");
        }

        Long userId = jwtUtil.extractUserId(jwt);
        return authService.getCurrentUser(userId);
    }

    /**
     * Verify user identity for password reset.
     * Checks if email, name, and phone match a registered user.
     */
    @PostMapping("/verify-identity")
    public Map<String, Object> verifyIdentity(@Valid @RequestBody ResetPasswordRequest request) {
        boolean verified = authService.verifyIdentity(
                request.getEmail(),
                request.getName(),
                request.getPhone()
        );

        Map<String, Object> response = new java.util.HashMap<>();
        response.put("verified", verified);
        return response;
    }

    /**
     * Reset password after identity verification.
     * Re-verifies identity before changing password for security.
     */
    @PatchMapping("/reset-password")
    public String resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(
                request.getEmail(),
                request.getName(),
                request.getPhone(),
                request.getNewPassword()
        );
        return "Password reset successfully";
    }
}

