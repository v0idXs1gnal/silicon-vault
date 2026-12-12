package com.siliconvault.service;

// Exception thrown when a basket line asks for more stock than is available. 
// As a RuntimeException, it rolls back the checkout transaction.
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String productName) {
        super("Not enough stock available for " + productName + ".");
    }
}