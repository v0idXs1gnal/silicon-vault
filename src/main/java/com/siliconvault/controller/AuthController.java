package com.siliconvault.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.siliconvault.dto.BasketStore;
import com.siliconvault.dto.LoginForm;
import com.siliconvault.dto.LoginResult;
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

    // Authenticates the submitted credentials; on success, rotates the session ID and stores the user ID.
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult result, HttpSession session, HttpServletRequest request) {

        if (result.hasErrors()) {
            return "login";
        }

        LoginResult loginResult = userService.authenticate(form.getEmail(), form.getPassword());

        // Handle the login result and provide appropriate feedback to the user.
        if (loginResult.status() == LoginResult.Status.LOCKED) {
            result.reject("login.locked", "Account temporarily locked. Try again in 15 minutes or less."); // Account locked
            return "login";
        }

        if (loginResult.status() == LoginResult.Status.INVALID_CREDENTIALS) {
            result.reject("login.invalid", "Invalid email or password."); // Invalid credemtials
            return "login";
        }

        request.changeSessionId(); // Prevents session fixation.
        HttpSession newSession = request.getSession(); // Get the new session after ID change
        newSession.setAttribute("userId", loginResult.userId()); // Succesful login

        // Carry any guest basket items over to the user's basket.
        BasketStore store = (BasketStore) session.getAttribute("basketStore");
        if (store != null) {
            store.mergeGuestIntoUser(loginResult.userId());
        }

        // Check if the user was trying to access the checkout page before logging in.
        boolean returnToCheckout = Boolean.TRUE.equals(newSession.getAttribute("returnToCheckout"));
        newSession.removeAttribute("returnToCheckout");

        // Redirect the user to the checkout page if they were trying to access it, otherwise redirect to the home page.
        return returnToCheckout ? "redirect:/checkout" : "redirect:/";
    }

    // Ends the session.
    @PostMapping("/logout")
    public String logout(HttpSession session, HttpServletRequest request) {
        BasketStore store = (BasketStore) session.getAttribute("basketStore");
        session.invalidate();

        if (store != null) {
            request.getSession().setAttribute("basketStore", store); // Preserve all baskets across logout.
        }
        return "redirect:/login";
    }
}