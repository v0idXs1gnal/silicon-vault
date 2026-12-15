package com.siliconvault.dto;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// DTO for managing a shopping basket, allowing items to be added or removed.
public class Basket {

    private final Map<Long, Integer> items = new LinkedHashMap<>();

    // Returns unmofifiable view of the items in the basket, preserving insertion order.
    public Map<Long, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    // Adds an item to the basket, incrementing quantity if it already exists.
    public void addItem(Long productId, int quantity) {
        int currentQuantity = items.getOrDefault(productId, 0);
        items.put(productId, currentQuantity +  quantity);
    }

    // Updates the quantity of an existing basket item.
    public void updateQuantity(Long productId, int quantity) {
        items.put(productId, quantity);
    }

    // Removes an item from the basket.
    public void removeItem(Long productId) {
        items.remove(productId);
    }

    // Removes all items from the basket.
    public void clear() {
        items.clear();
    }
}
