package com.siliconvault.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "orders") // "orders" is used here because ORDER is a reserved keyword in SQL.
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many orders belong to one user; user_id stores the foreign key.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Timestamp for when the order was placed.
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Shipping name for the order.
    @NotBlank
    @Size(max = 255)
    @Column(name = "shipping_name", nullable = false, length = 255)
    private String shippingName;

    // Shipping address for the order.
    @NotBlank
    @Size(max = 500)
    @Column(name = "shipping_address", nullable = false, length = 500)
    private String shippingAddress;

    // One order has many items. Saving the order also saves its items.
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
        // JPA needs a no-argument constructor.
    }

    // Constructs a new order for a user with shipping details, setting the creation timestamp.
    public Order(User user, String shippingName, String shippingAddress) {
        this.user = user;
        this.shippingName = shippingName;
        this.shippingAddress = shippingAddress;
        this.createdAt = LocalDateTime.now();
    }

    // Keeps both sides of the relationship in sync.
    public void addItem(OrderItem item) {
        item.setOrder(this);
        items.add(item);
    }

    // Calculates the total cost of the order by summing the line totals of all items.
    public BigDecimal getTotal() {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getShippingName() {
        return shippingName;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }
}
