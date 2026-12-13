package com.siliconvault.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.siliconvault.service.OrderService;

import jakarta.servlet.http.HttpSession;


@Controller
public class ProfileController {

    private final OrderService orderService;

    public ProfileController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Displays the user's profile page, including their order history.
    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        model.addAttribute("orders", orderService.getOrderHistory(userId));
        return "profile";
    }
}
