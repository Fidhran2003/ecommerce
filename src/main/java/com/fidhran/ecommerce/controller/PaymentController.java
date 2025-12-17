package com.fidhran.ecommerce.controller;

import com.fidhran.ecommerce.dto.PaymentRequestDTO;
import com.fidhran.ecommerce.dto.PaymentResponseDTO;
import com.fidhran.ecommerce.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) { this.paymentService = paymentService; }

    /**
     * Process a payment (dummy).
     * POST /api/payments/process
     * Body: { "orderId": 1, "method":"CARD", "amount":1000.00, "transactionId":"tx-123" }
     */
    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@Valid @RequestBody PaymentRequestDTO request) {
        try {
            PaymentResponseDTO resp = paymentService.processPayment(request);
            return ResponseEntity.created(URI.create("/api/payments/" + resp.getId())).body(resp);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Payment processing failed", "details", ex.getMessage()));
        }
    }

    /**
     * Get payment by id
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPayment(@PathVariable Long id) {
        try {
            PaymentResponseDTO resp = paymentService.getPaymentById(id);
            return ResponseEntity.ok(resp);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to get payment", "details", ex.getMessage()));
        }
    }

    /**
     * Get payments for an order
     * GET /api/payments?orderId=1
     */
    @GetMapping
    public ResponseEntity<?> getPaymentsByOrder(@RequestParam Long orderId) {
        try {
            List<PaymentResponseDTO> list = paymentService.getPaymentsByOrderId(orderId);
            return ResponseEntity.ok(list);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to fetch payments", "details", ex.getMessage()));
        }
    }
}

