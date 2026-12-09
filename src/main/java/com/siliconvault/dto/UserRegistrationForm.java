package com.siliconvault.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Holds and validates the information submitted by the registration form.
public class UserRegistrationForm {

    // Email requires valid format.
    @NotBlank(message = "Email is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 255, message = "Email cannot exceed 255 characters.")
    private String email;

    // Password requires minimum length and complexity and must be confirmed by the user.
    @NotBlank(message = "Password is required.")
    @Size(min = 15, message = "Password must be at least 15 characters.")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$", message = "Password must include an uppercase letter, a lowercase letter, and a number.")
    private String password;

    @NotBlank(message = "Please confirm your password.")
    private String confirmPassword;

    // BCrypt passwords cannot exceed 72 bytes in UTF-8 encoding.
    @AssertTrue(message = "Password is too long. Please use fewer characters.")
    public boolean isPasswordLengthValid() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    // Compare passwords only when both fields have been filled in.
    @AssertTrue(message = "Passwords do not match.")
    public boolean isPasswordConfirmationValid() {
        return password == null || password.isBlank()
                || confirmPassword == null || confirmPassword.isBlank()
                || password.equals(confirmPassword);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
