package com.siliconvault.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.siliconvault.model.Order;
import com.siliconvault.model.User;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Retrieves all orders associated with a specific user. Newest orders first (for the profile's order history).
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
