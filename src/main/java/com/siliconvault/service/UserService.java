package com.siliconvault.service;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.siliconvault.dto.LoginResult;
import com.siliconvault.dto.UserRegistrationForm;
import com.siliconvault.model.User;
import com.siliconvault.repository.UserRepository;

// Service class for user-related operations.
@Service
@Validated
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Checks for an existing account during registration without treating email capitalization as significant.
    public boolean isEmailRegistered(String email) {
        return userRepository.existsByEmailIgnoreCase(email);
    }

    // Registers a validated user, returning false if the email is already taken.
    public boolean registerUser(@NotNull @Valid UserRegistrationForm form) {
        String email = form.getEmail().toLowerCase(Locale.ROOT);

        if (isEmailRegistered(email)) {
            return false; // Email already registered
        }

        // Hash the password using BCrypt and save the new user to the database.
        String passwordHash = passwordEncoder.encode(form.getPassword());
        User newUser = new User(email, passwordHash);
        userRepository.save(newUser);
        return true;
    }

    // Authenticates a user and applies a temporary lock after repeated failures.
    public LoginResult authenticate(String email, String rawPassword) {
        Optional<User> found = userRepository.findByEmailIgnoreCase(email);
        if (found.isEmpty()) {
            return new LoginResult(LoginResult.Status.INVALID_CREDENTIALS, null);
        }

        User user = found.get();
        LocalDateTime now = LocalDateTime.now();

        // Reject login attempts while the account is temporarily locked.
        if (user.getLockUntil() != null) {
            if (user.getLockUntil().isAfter(now)) {
                return new LoginResult(LoginResult.Status.LOCKED, null);
            }
            // The lock has expired, so allow a fresh set of attempts.
            user.resetFailedAttempts();
        }

        // BCrypt only supports passwords up to 72 UTF-8 bytes.
        boolean passwordValid = rawPassword.getBytes(StandardCharsets.UTF_8).length <= 72
                && passwordEncoder.matches(rawPassword, user.getPasswordHash());

        if (passwordValid) {
            // Successful authentication clears the failed-attempt counter.
            user.resetFailedAttempts();
            userRepository.save(user);
            return new LoginResult(LoginResult.Status.SUCCESS, user.getId());
        }

        // Increment the failed-attempt counter and lock the account if necessary.
        user.incrementFailedAttempts();
        if (user.getFailedAttempts() >= 5) {
            user.lockUntil(LocalDateTime.now().plusMinutes(15));
            userRepository.save(user);
            return new LoginResult(LoginResult.Status.LOCKED, null);
        }
        userRepository.save(user);
        return new LoginResult(LoginResult.Status.INVALID_CREDENTIALS, null);
    }
}