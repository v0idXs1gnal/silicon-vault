package com.siliconvault.service;

import java.nio.charset.StandardCharsets;

import java.util.Locale;
import java.util.Optional;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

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

    // Login method that checks if the provided email and password match a registered user. Returns User if successful.
    public Optional<User> authenticate(String email, String rawPassword) {
        // Prevents processing passwords longer than 72 bytes since BCrypt cannot handle them.
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            return Optional.empty();
        }
        return userRepository.findByEmailIgnoreCase(email)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()));
    }
}