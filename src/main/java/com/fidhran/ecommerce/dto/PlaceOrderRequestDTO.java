package com.fidhran.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Place order request: we take shippingAddress here.
 * userId is passed as query param (for now).
 */
public class PlaceOrderRequestDTO {

    @NotBlank(message = "shippingAddress is required")
    private String shippingAddress;

    private String paymentMethod; // e.g., "COD", "CARD", "UPI" (optional for now)

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}

