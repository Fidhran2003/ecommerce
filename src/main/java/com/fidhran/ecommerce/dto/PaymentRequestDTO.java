package com.fidhran.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Request to process a payment.
 * - orderId: required
 * - method: optional but recommended (CARD, UPI, COD)
 * - amount: required (must match order total in dummy implementation)
 * - transactionId: optional (external payment gateway transaction)
 */
public class PaymentRequestDTO {

    @NotNull(message = "orderId is required")
    private Long orderId;

    @Size(max = 50)
    private String method;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be > 0")
    private BigDecimal amount;

    private String transactionId;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
}

