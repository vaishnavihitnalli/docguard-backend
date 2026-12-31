
package com.docexp.Document_exp_project;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppUserService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser registerUser(
            String fullName,
            String username,
            String email,
            String phoneNumber,
            String rawPassword) {

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        String cleanFullName = fullName.trim();
        String cleanUsername = username.trim();
        String cleanEmail = email.trim().toLowerCase();

        String cleanPhone = null;
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) {
            cleanPhone = phoneNumber.trim();
        }

        if (userRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException(
                    "Username is already registered.");
        }

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new IllegalArgumentException(
                    "Email is already registered.");
        }

        AppUser user = new AppUser();
        user.setFullName(cleanFullName);
        user.setUsername(cleanUsername);
        user.setEmail(cleanEmail);
        user.setPhoneNumber(cleanPhone);

        // Store only the BCrypt-encoded password.
        user.setPassword(passwordEncoder.encode(rawPassword));

        return userRepository.save(user);
    }
}
