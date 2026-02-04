package com.weddingflowers.config;

import com.weddingflowers.model.Role;

import com.weddingflowers.model.User;
import com.weddingflowers.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Initializes the application with essential data on startup.
 * Creates or updates the owner/admin account.
 * Credentials are loaded from environment variables for security.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Owner credentials loaded from environment variables
    @Value("${owner.email}")
    private String ownerEmail;

    @Value("${owner.password}")
    private String ownerPassword;

    @Value("${owner.name}")
    private String ownerName;

    @Value("${owner.phone}")
    private String ownerPhone;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createOrUpdateOwner();
    }

    private void createOrUpdateOwner() {
        // First, try to find existing owner by ROLE (not email)
        // This ensures we update the existing owner even if email changes in .env
        Optional<User> existingOwnerByRole = userRepository.findByRole(Role.OWNER);

        if (existingOwnerByRole.isPresent()) {
            // Update existing owner's ALL fields from .env
            User owner = existingOwnerByRole.get();
            String oldEmail = owner.getEmail();
            
            owner.setEmail(ownerEmail);
            owner.setName(ownerName);
            owner.setPhone(ownerPhone);
            owner.setPasswordHash(passwordEncoder.encode(ownerPassword));
            owner.setRole(Role.OWNER);
            userRepository.save(owner);
            
            if (!oldEmail.equals(ownerEmail)) {
                System.out.println("✅ Owner account updated (email changed: " + oldEmail + " -> " + ownerEmail + ")");
            } else {
                System.out.println("✅ Owner account credentials updated: " + ownerEmail);
            }
        } else {
            // Check if there's a user with the owner email (but not owner role)
            Optional<User> existingUserByEmail = userRepository.findByEmail(ownerEmail);
            
            if (existingUserByEmail.isPresent()) {
                // Promote this user to OWNER
                User owner = existingUserByEmail.get();
                owner.setName(ownerName);
                owner.setPhone(ownerPhone);
                owner.setPasswordHash(passwordEncoder.encode(ownerPassword));
                owner.setRole(Role.OWNER);
                userRepository.save(owner);
                System.out.println("✅ User promoted to Owner: " + ownerEmail);
            } else {
                // Create new owner account
                User owner = new User();
                owner.setName(ownerName);
                owner.setEmail(ownerEmail);
                owner.setPhone(ownerPhone);
                owner.setPasswordHash(passwordEncoder.encode(ownerPassword));
                owner.setRole(Role.OWNER);
                userRepository.save(owner);
                System.out.println("✅ Owner account created: " + ownerEmail);
            }
        }
    }
}

