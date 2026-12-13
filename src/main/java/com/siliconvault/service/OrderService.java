package com.siliconvault.service;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.siliconvault.model.Order;
import com.siliconvault.model.OrderItem;
import com.siliconvault.model.Product;
import com.siliconvault.model.User;
import com.siliconvault.repository.OrderRepository;
import com.siliconvault.repository.ProductRepository;
import com.siliconvault.repository.UserRepository;

// Service class for order-related operations.
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // Places an order atomically; if any line fails, the stock changes and the order are all rolled back.
    @Transactional
    public Order placeOrder(Long userId, Map<Long, Integer> basketItems, String shippingName, String shippingAddress) {
        
        // Validate that the basket is not empty.
        if (basketItems.isEmpty()) {
            throw new IllegalArgumentException("Basket is empty.");
        }

        // Fetch the user placing the order; throw an exception if the user does not exist.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Order order = new Order(user, shippingName, shippingAddress);

        // Lock products in ID order to reduce the risk of deadlocks during concurrent checkouts.
        for (Long productId : new TreeSet<>(basketItems.keySet())) {
            int quantity = basketItems.get(productId);

            // Lock the product row for update to mitigate concurrent checkouts from overselling stock.
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product no longer exists."));

            // If the requested quantity exceeds available stock, throw an exception to roll back the transaction.
            if (quantity > product.getStock()) {
                throw new InsufficientStockException(product.getName());
            }

            // Deduct the purchased quantity from stock and add the order item to the order.
            product.setStock(product.getStock() - quantity);
            order.addItem(new OrderItem(product, quantity));
        }

        // Save the order and its items.
        return orderRepository.save(order);
    }

    // Retrieves the order history for a user, ordered from newest to oldest.
    @Transactional(readOnly = true)
    public List<Order> getOrderHistory(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("User not found."));

        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }
}