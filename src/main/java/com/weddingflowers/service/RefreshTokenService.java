package com.weddingflowers.service;

import com.weddingflowers.model.RefreshToken;
import com.weddingflowers.model.User;
import com.weddingflowers.repository.OrderRepository;
import com.weddingflowers.repository.RefreshTokenRepository;
import com.weddingflowers.exception.model.UnauthorizedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

/**
 * Service to manage refresh tokens for customer session persistence.
 * Token expiration is based on the farthest order delivery date.
 */
@Service
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Value("${jwt.refresh.default-expiration-days:30}")
    private int defaultExpirationDays;

    /**
     * Creates a new refresh token for a customer.
     * Expiration is set to the farthest delivery date or default if no orders.
     */
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        // Delete any existing tokens for this user
        refreshTokenRepository.deleteByUser(user);

        Instant expiryDate = calculateExpiryDate(user.getId());

        RefreshToken refreshToken = new RefreshToken(
                UUID.randomUUID().toString(),
                user,
                expiryDate);

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Calculates expiry date based on farthest delivery date or default.
     */
    private Instant calculateExpiryDate(Long userId) {
        Optional<LocalDate> farthestDeliveryDate = orderRepository.findFarthestDeliveryDateByUserId(userId);

        if (farthestDeliveryDate.isPresent() && farthestDeliveryDate.get().isAfter(LocalDate.now())) {
            // Add 1 day buffer after the farthest delivery date
            return farthestDeliveryDate.get()
                    .plusDays(1)
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant();
        } else {
            // Default expiration if no future orders
            return Instant.now().plus(defaultExpirationDays, ChronoUnit.DAYS);
        }
    }

    /**
     * Finds and validates a refresh token.
     */
    public RefreshToken findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
    }

    /**
     * Verifies that a refresh token is not expired.
     */
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw new UnauthorizedException("Refresh token has expired. Please login again.");
        }
        return token;
    }

    /**
     * Updates the expiration date when a new order is placed.
     * Should be called after order creation.
     */
    @Transactional
    public void updateExpirationForUser(Long userId) {
        refreshTokenRepository.findByUser(new User(userId))
                .ifPresent(token -> {
                    Instant newExpiry = calculateExpiryDate(userId);
                    if (newExpiry.isAfter(token.getExpiryDate())) {
                        token.setExpiryDate(newExpiry);
                        refreshTokenRepository.save(token);
                    }
                });
    }

    /**
     * Revokes all refresh tokens for a user (logout).
     */
    @Transactional
    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
    }

    /**
     * Cleanup expired tokens (can be scheduled).
     */
    @Transactional
    public void cleanupExpiredTokens() {
        refreshTokenRepository.deleteExpiredTokens(Instant.now());
    }
}
