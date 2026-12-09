package com.siliconvault.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.siliconvault.dto.UserRegistrationForm;
import com.siliconvault.service.UserService;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Displays the user registration form.
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationForm", new UserRegistrationForm());
        return "register";
    }

    // Handles user registration, validating the form and checking for existing email.
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registrationForm") UserRegistrationForm form,
            BindingResult result, 
            RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "register"; // Return to the registration form if validation fails.
        }

        if (!userService.registerUser(form)) {
            result.rejectValue("email", "email.exists", "An account with this email already exists.");
            return "register"; // Return to the registration form if email is already registered.
        }

        redirectAttributes.addFlashAttribute("successMessage", "Your account has been created.");
        return "redirect:/register"; // Redirect to the registration page with a success message after successful registration.
    }
}
