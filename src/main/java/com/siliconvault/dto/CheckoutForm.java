package com.siliconvault.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO for capturing shipping details at checkout.
public class CheckoutForm {

    // Shipping name for the order.
    @NotBlank(message = "Shipping name is required.")
    @Size(max = 255, message = "Shipping name must be 255 characters or less.")
    private String shippingName;
    
    // Shipping address for the order.
    @NotBlank(message = "Shipping address is required.")
    @Size(max = 500, message = "Shipping address must be 500 characters or less.")
    private String shippingAddress;

    public String getShippingName() {
        return shippingName;
    }

    public void setShippingName(String shippingName) {
        this.shippingName = shippingName;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
}