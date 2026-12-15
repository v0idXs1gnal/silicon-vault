package com.siliconvault.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.siliconvault.dto.Basket;
import com.siliconvault.dto.BasketStore;
import com.siliconvault.model.Product;
import com.siliconvault.repository.ProductRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class BasketController {
    
    private final ProductRepository productRepository;

    public BasketController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Handles adding an item to the shopping basket, checking for stock availability.
    @PostMapping("/basket/add/{productId}")
    public String addItem(@PathVariable("productId") Long productId,
            @RequestParam(name = "quantity", defaultValue = "1") int quantity,
            HttpSession session, RedirectAttributes redirectAttributes) {

        // Check if the product exists in the database
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        
        Basket basket = currentBasket(session);
        int currentQuantity = basket.getItems().getOrDefault(productId, 0);
        
        // Check the requested amount against the stock not already in this basket.
        if (quantity < 1 || quantity > product.getStock() - currentQuantity) {
            redirectAttributes.addFlashAttribute("basketMessage", "Please choose a quantity within the available stock.");
            return "redirect:/products/" + productId;
        }

        // Add the product to the basket with the specified quantity.
        basket.addItem(productId, quantity);
        redirectAttributes.addFlashAttribute("basketMessage", "Product added to basket.");
        return "redirect:/products/" + productId; // Redirect back to the product page.
    }

    // Displays the current contents of the shopping basket.
    @GetMapping("/basket")
    public String showBasket(HttpSession session, Model model) {
        Basket basket = currentBasket(session);
        BigDecimal subtotal = BigDecimal.ZERO;

        // Retrieve the products in the basket to display their details.
        List<Product> products = new ArrayList<>();
        for (Long productId : basket.getItems().keySet()) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            products.add(product);

            // Calculate the subtotal for the basket.
            int quantity = basket.getItems().get(productId);
            subtotal = subtotal.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
        }

        model.addAttribute("basket", basket);
        model.addAttribute("products", products);
        model.addAttribute("subtotal", subtotal);
        return "basket";
    }

    // Handles updating the quantity of an item in the shopping basket, ensuring it does not exceed stock.
    @PostMapping("/basket/update/{productId}")
    public String updateQuantity(@PathVariable("productId") Long productId,
            @RequestParam("quantity") int quantity, HttpSession session, RedirectAttributes redirectAttributes) {

        Basket basket = currentBasket(session);

        // Check if the product is in the basket before attempting to update its quantity.
        if (!basket.getItems().containsKey(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Basket item not found");
        }

        // Check if the product exists in the database
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        // Validate the requested quantity against the product's stock.
        if (quantity < 1 || quantity > product.getStock()) {
            redirectAttributes.addFlashAttribute("basketMessage",
                    "Quantity must be at least 1 and cannot exceed available stock.");
            return "redirect:/basket";
        }

        // Update the quantity of the product in the basket.
        basket.updateQuantity(productId, quantity);
        return "redirect:/basket";
    }

    // Handles removing an item from the shopping basket.
    @PostMapping("/basket/remove/{productId}")
    public String removeItem(@PathVariable("productId") Long productId, HttpSession session) {
        Basket basket = currentBasket(session);

        // Check if the product is in the basket before attempting to remove it.
        if (!basket.getItems().containsKey(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Basket item not found");
        }

        basket.removeItem(productId);
        return "redirect:/basket";
    }

    // Retrieves the current basket for the user, whether they are logged in or a guest.
    private Basket currentBasket(HttpSession session) {
        return BasketStore.fromSession(session).getBasket((Long) session.getAttribute("userId"));
    }
}