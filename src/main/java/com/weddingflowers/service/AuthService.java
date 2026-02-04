package com.weddingflowers.service;

import com.weddingflowers.model.*;
import com.weddingflowers.model.Role;
import com.weddingflowers.model.User;
import com.weddingflowers.repository.UserRepository;
import com.weddingflowers.security.JwtUtil;
import com.weddingflowers.exception.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@SuppressWarnings("null")
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private RefreshTokenService refreshTokenService;

    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);

        userRepository.save(user);
    }

    public Map<String, Object> login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("User not found"));

        String token;
        Map<String, Object> response = new HashMap<>();

        // For CUSTOMER role: use 48-hour access token and create refresh token
        if (user.getRole() == Role.CUSTOMER) {
            token = jwtUtil.generateCustomerToken(user.getEmail(), user.getRole().name(), user.getId());

            // Create refresh token for customer
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
            response.put("refreshToken", refreshToken.getToken());
            response.put("refreshTokenExpiry", refreshToken.getExpiryDate().toString());
        } else {
            // For OWNER/STAFF: use default token (no refresh token)
            token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        }

        // Create nested user object as frontend expects
        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("name", user.getName());
        userData.put("email", user.getEmail());
        userData.put("role", user.getRole().name());

        response.put("token", token);
        response.put("user", userData);

        return response;
    }

    /**
     * Refreshes the access token using a valid refresh token.
     * Only for CUSTOMER role.
     */
    public Map<String, Object> refreshToken(String refreshTokenStr) {
        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenStr);
        refreshTokenService.verifyExpiration(refreshToken);

        User user = refreshToken.getUser();

        if (user.getRole() != Role.CUSTOMER) {
            throw new ForbiddenException("Refresh tokens are only for customers");
        }

        // Generate new access token
        String newToken = jwtUtil.generateCustomerToken(user.getEmail(), user.getRole().name(), user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", newToken);
        response.put("refreshToken", refreshToken.getToken());

        return response;
    }

    /**
     * Logs out a customer by revoking their refresh token.
     */
    public void logout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        refreshTokenService.deleteByUser(user);
    }

    public Map<String, Object> ownerLogin(LoginRequest request) {
        Map<String, Object> response = login(request);
        if (!"OWNER".equals(response.get("role"))) {
            throw new ForbiddenException("Access Denied: Not an Owner");
        }
        return response;
    }

    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public Map<String, Object> getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("role", user.getRole().name());

        return response;
    }

    /**
     * Verifies user identity by checking email, name, and phone match.
     * Used for forgot password flow.
     */
    public boolean verifyIdentity(String email, String name, String phone) {
        return userRepository.findByEmailAndNameAndPhoneForReset(email, name, phone).isPresent();
    }

    /**
     * Resets user password after verifying identity.
     * Re-verifies identity before changing password for security.
     */
    public void resetPassword(String email, String name, String phone, String newPassword) {
        User user = userRepository.findByEmailAndNameAndPhoneForReset(email, name, phone)
                .orElseThrow(() -> new BadRequestException("Invalid identity verification"));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}

