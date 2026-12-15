package com.siliconvault.dto;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

// DTO for managing shopping baskets for both guest users and logged-in users.
public class BasketStore {

    private final Basket guestBasket = new Basket();
    private final Map<Long, Basket> userBaskets = new HashMap<>();

    // Retrieves the appropriate basket based on the user's login status.
    public Basket getBasket(Long userId) {
        if (userId == null) {
            return guestBasket;
        }
        
        return userBaskets.computeIfAbsent(userId, id -> new Basket());
    }

    // Returns the total number of items in the basket for a given user.
    public long getItemCount(Long userId) {
        Basket basket = userId == null ? guestBasket : userBaskets.get(userId);
        if (basket == null) {
            return 0;
        }
        return basket.getItems().values().stream().mapToLong(Integer::longValue).sum();
    }

    // Moves guest basket items into the user's basket, adding quantities for matching products.
    public void mergeGuestIntoUser(Long userId) {
        Basket userBasket = getBasket(userId);

        guestBasket.getItems().forEach((productId, quantity) ->
                userBasket.updateQuantity(productId, userBasket.getItems().getOrDefault(productId, 0) + quantity));

        guestBasket.clear(); // Clear the guest basket after merging.
    }

    // Returns the store held in the session, creating it if needed.
    public static BasketStore fromSession(HttpSession session) {
        BasketStore store = (BasketStore) session.getAttribute("basketStore");
        if (store == null) {
            store = new BasketStore();
            session.setAttribute("basketStore", store); 
        }
        return store;
    }
}