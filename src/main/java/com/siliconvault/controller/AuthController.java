package com.siliconvault.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.siliconvault.dto.LoginForm;
import com.siliconvault.dto.UserRegistrationForm;
import com.siliconvault.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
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
        return "redirect:/login"; // Redirect to the login form with a success message after successful registration.
    }

    // Displays the login form.
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }

    // Verifies credentials and stores the user's id in the session.
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult result, HttpSession session, HttpServletRequest request) {

        if (result.hasErrors()) {
            return "login";
        }

        var user = userService.authenticate(form.getEmail(), form.getPassword());
        if (user.isEmpty()) {
            // Generic message to prevent revealing which accounts exist.
            result.reject("login.invalid", "Invalid email or password.");
            return "login";
        }

        request.changeSessionId(); // Prevents session fixation.
        request.getSession().setAttribute("userId", user.get().getId());
        return "redirect:/products";
    }

    // Ends the session.
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
