package com.siliconvault.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.siliconvault.dto.Basket;
import com.siliconvault.dto.BasketStore;
import com.siliconvault.dto.CheckoutForm;
import com.siliconvault.model.Order;
import com.siliconvault.model.Product;
import com.siliconvault.repository.ProductRepository;
import com.siliconvault.service.InsufficientStockException;
import com.siliconvault.service.OrderService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class OrderController {

    public final OrderService orderService;
    public final ProductRepository productRepository;

    public OrderController(OrderService orderService, ProductRepository productRepository) {
        this.orderService = orderService;
        this.productRepository = productRepository;
    }

    // Shows the basket review and the shipping form. Only signed-in users can reach this (AuthInterceptor).
    @GetMapping("/checkout")
    public String showCheckout(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Basket basket = currentBasket(session);

        if (basket.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("basketMessage", "Your basket is empty.");
            return "basket"; // Redirect to the basket page if it's empty.
        }

        model.addAttribute("checkoutForm", new CheckoutForm());
        addBasketSummary(model, basket);
        return "checkout";
    }

    // Validates teh shipping details and places the order; the basket is cleared only if the order succeeds.
    @PostMapping("/checkout")
    public String placeOrder(@Valid @ModelAttribute("checkoutForm") CheckoutForm form,
            BindingResult result, HttpSession session, Model model, RedirectAttributes redirectAttributes) {

        Basket basket = currentBasket(session);

        if (basket.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("basketMessage", "Your basket is empty.");
            return "redirect:/basket"; // Redirect to the basket page if it's empty.
        }

        if (result.hasErrors()) {
            addBasketSummary(model, basket);
            return "checkout"; // Return to the checkout form if validation fails.
        }

        // Attempt to place the order; if stock is insufficient, catch the exception and return to the checkout form.
        try {
            Order order = orderService.placeOrder((Long) session.getAttribute("userId"),
                    new LinkedHashMap<>(basket.getItems()), form.getShippingName().trim(),
                    form.getShippingAddress().trim());

            basket.clear(); // Clear the basket only if the order is successfully placed.

            // Add order details to redirect attributes for the confirmation page.
            redirectAttributes.addFlashAttribute("orderId", order.getId());
            redirectAttributes.addFlashAttribute("orderTotal", order.getTotal());
            return "redirect:/checkout/confirmation"; // Redirect to the order confirmation page.

        } catch (InsufficientStockException e) {
            result.reject("checkout.stock", e.getMessage());
            addBasketSummary(model, basket);
            return "checkout"; // Return to the checkout form if there's insufficient stock.
        }
    }

    // Shows the confirmation once; a refresh sends the user back to the product catalog.
    @GetMapping("/checkout/confirmation")
    public String showConfirmation(Model model) {
        if (!model.containsAttribute("orderId")) {
            return "redirect:/products"; // Redirect to the product catalog if there's no order ID in the model.
        }
        return "confirmation"; // Show the order confirmation page.
    }
    
    private Basket currentBasket(HttpSession session) {
        return BasketStore.fromSession(session).getBasket((Long) session.getAttribute("userId"));
    }

    // Loads the basket's products and subtotal for teh review table.
    private void addBasketSummary(Model model, Basket basket) {
        BigDecimal subtotal = BigDecimal.ZERO;
        List<Product> products = new ArrayList<>();

        // Retrieve the products in the basket to display their details.
        for (Long productId : basket.getItems().keySet()) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            products.add(product);
            // Calculate the subtotal for the basket.
            subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(basket.getItems().get(productId)))); // 
        }

        // Add the basket, products, and subtotal to the model for rendering in the view.
        model.addAttribute("basket", basket);
        model.addAttribute("products", products);
        model.addAttribute("subtotal", subtotal);
    }
}