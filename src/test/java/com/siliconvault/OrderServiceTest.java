package com.siliconvault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.siliconvault.model.Category;
import com.siliconvault.model.Order;
import com.siliconvault.model.Product;
import com.siliconvault.model.User;
import com.siliconvault.repository.CategoryRepository;
import com.siliconvault.repository.OrderRepository;
import com.siliconvault.repository.ProductRepository;
import com.siliconvault.repository.UserRepository;
import com.siliconvault.service.InsufficientStockException;
import com.siliconvault.service.OrderService;

// Integration tests for the OrderService, focusing on order placement and stock management.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:order-service-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    private User user;
    private Product firstProduct;
    private Product secondProduct;

    // Set the session attribute directly to simulate a signed-in user.
    @BeforeEach
    void setUp() {
        String uniqueId = UUID.randomUUID().toString();
        user = userRepository.save(new User(uniqueId + "@example.com", "test-hash"));
        Category category = categoryRepository.save(new Category("Test" + uniqueId));
        

        firstProduct = productRepository.save(new Product(
                "First Product", "Test Brand", category, new BigDecimal("10.00"), 5, "Description", "Specifications", "/test.png"));
        secondProduct = productRepository.save(new Product(
                "Second Product", "Test Brand", category, new BigDecimal("20.00"), 1, "Description", "Specifications", "/test2.png"));
    }

    // Tests that placing an order with sufficient stock reduces the stock correctly and saves the order.
    @Test
    void checkoutSavesOrderAndPurchasePrice() {
        Order order = orderService.placeOrder(user.getId(), Map.of(firstProduct.getId(), 2), "Test Name", "Test Address");

        // Verify that the stock of the first product has been reduced by the ordered quantity.
        assertEquals(3, productRepository.findById(firstProduct.getId())
                .orElseThrow().getStock().intValue());

        // Change the current price after the order to check the saved price.
        Product product = productRepository.findById(firstProduct.getId()).orElseThrow();
        product.setPrice(new BigDecimal("15.00"));
        productRepository.save(product);

        // Retrieve the order from the database to verify that the purchase price was saved correctly.
        Order savedOrder = orderService.getOrderHistory(user.getId()).get(0);
        assertEquals(order.getId(), savedOrder.getId());
        assertEquals(2, savedOrder.getItems().get(0).getQuantity());
        assertEquals(0, new BigDecimal("10.00")
                .compareTo(savedOrder.getItems().get(0).getUnitPriceAtPurchase()));
    }

    // Tests that an order with insufficient stock rolls back the transaction, leaving stock levels unchanged and no order saved.
    @Test
    void insufficientStockRollsBackCheckout() {
        long ordersBefore = orderRepository.count();

        // The first product has enough stock; the second does not.
        assertThrows(InsufficientStockException.class, () ->
                orderService.placeOrder(user.getId(), Map.of(firstProduct.getId(), 2, secondProduct.getId(), 2), "Test Name", "Test Address"));

        // Verify that the stock of both products remains unchanged.
        assertEquals(5, productRepository.findById(firstProduct.getId())
                .orElseThrow().getStock().intValue());
        assertEquals(1, productRepository.findById(secondProduct.getId())
                .orElseThrow().getStock().intValue());
        assertEquals(ordersBefore, orderRepository.count());
    }
}