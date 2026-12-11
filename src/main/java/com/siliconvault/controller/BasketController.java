package com.siliconvault.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
            HttpSession session, RedirectAttributes redirectAttributes) {

        // Check if the product exists in the database
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        
        Basket basket = currentBasket(session);
        int quantity = basket.getItems().getOrDefault(productId, 0);
        
        // Check if the product is out of stock before adding it to the basket.
        if (quantity >= product.getStock()) {
            redirectAttributes.addFlashAttribute("basketMessage", "No more stock is available.");
            return "redirect:/products/" + productId;
        }

        // Add the product to the basket.
        basket.addItem(productId);
        redirectAttributes.addFlashAttribute("basketMessage", "Product added to basket.");
        return "redirect:/products/" + productId; // Redirect back to the product page.
    }

    // Displays the current contents of the shopping basket.
    @GetMapping("/basket")
    public String showBasket(HttpSession session, Model model) {
        Basket basket = currentBasket(session);

        // Retrieve the products in the basket to display their details.
        List<Product> products = new ArrayList<>();
        for (Long productId : basket.getItems().keySet()) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
            products.add(product);
        }

        model.addAttribute("basket", basket);
        model.addAttribute("products", products);
        return "basket";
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

    // Returns the basket for the current user or guest, creating the store if needed.
    private Basket currentBasket(HttpSession session) {
        BasketStore store = (BasketStore) session.getAttribute("basketStore");
        if (store == null) {
            store = new BasketStore();
            session.setAttribute("basketStore", store);
        }
        return store.getBasket((Long) session.getAttribute("userId"));
    }
}
