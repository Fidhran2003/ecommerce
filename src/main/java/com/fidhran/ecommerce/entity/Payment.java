package com.fidhran.ecommerce.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "payments",
       indexes = {
           @Index(name = "idx_payment_order", columnList = "order_id"),
           @Index(name = "idx_payment_status", columnList = "status")
       })
public class Payment implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Status {
        INITIATED, SUCCESS, FAILED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // reference to order
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // e.g. "CARD", "UPI", "COD"
    @Column(name = "method", length = 50)
    private String method;

    @Column(name = "transaction_id", length = 200)
    private String transactionId;

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private Status status = Status.INITIATED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Payment() {
        this.createdAt = Instant.now();
    }

    public Payment(Order order, String method, String transactionId, BigDecimal amount, Status status) {
        this.order = order;
        this.method = method;
        this.transactionId = transactionId;
        this.amount = amount;
        this.status = status;
        this.createdAt = Instant.now();
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    // equals/hashCode on id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Payment)) return false;
        Payment that = (Payment) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return "Payment{" +
               "id=" + id +
               ", orderId=" + (order != null ? order.getId() : null) +
               ", amount=" + amount +
               ", status=" + status +
               '}';
    }
}
