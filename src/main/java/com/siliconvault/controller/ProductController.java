package com.siliconvault.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.siliconvault.model.Category;
import com.siliconvault.model.Product;
import com.siliconvault.repository.ProductRepository;
import com.siliconvault.repository.CategoryRepository;

@Controller
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Sends the site root to the product catalog until a dedicated landing page exists.
    @GetMapping("/")
    public String home() {
        return "redirect:/products";
    }

    // Retrieves products, optionally filtering by name and category, sorted alphabetically.
    @GetMapping("/products")
    public String showProducts(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "category", required = false) Long categoryId,
            Model model) {

        String searchTerm = search == null ? "" : search.trim();

        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found"));

            if (searchTerm.isEmpty()) {
                model.addAttribute("products",
                        productRepository.findByCategoryOrderByNameAsc(category));
            } else {
                model.addAttribute("products",
                        productRepository.findByCategoryAndNameContainingIgnoreCaseOrderByNameAsc(category, searchTerm));
            }
        } else if (searchTerm.isEmpty()) {
            model.addAttribute("products",
                    productRepository.findAllByOrderByNameAsc());
        } else {
            model.addAttribute("products",
                    productRepository.findByNameContainingIgnoreCaseOrderByNameAsc(searchTerm));
        }

        model.addAttribute("search", searchTerm);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categories", categoryRepository.findAll());
        return "products";
    }

    // Retrieves a single product by ID, including its category, or returns a 404 if not found.
    @GetMapping("/products/{id}")
    public String showProduct(@PathVariable("id") Long id, Model model) {
        Product product = productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        model.addAttribute("product", product);
        return "product";
    }
}
