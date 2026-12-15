package com.siliconvault.configuration;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Blocks guests from protected pages.
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false); // Avoids creating a session just to check authentication.

        // If there is no session or no authenticated user, redirect to the login page.
        if (session == null || session.getAttribute("userId") == null) {
            // Remember checkout when a guest attempts to open it with GET.
            if ("GET".equals(request.getMethod()) && "/checkout".equals(request.getServletPath())) {
                request.getSession().setAttribute("returnToCheckout", true);
            }
            
            response.sendRedirect(request.getContextPath() + "/login");
            return false; // Block the request from reaching the controller
        }
        return true; // Allow the request
    }
}
