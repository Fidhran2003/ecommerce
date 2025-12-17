package com.fidhran.ecommerce.controller;

import com.fidhran.ecommerce.dto.OrderResponseDTO;
import com.fidhran.ecommerce.dto.PlaceOrderRequestDTO;
import com.fidhran.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    // constructor
    public OrderController(OrderService orderService) { this.orderService = orderService; }

    /**
     * Place an order using the user's cart.
     * POST /api/orders/place?userId=1
     * Body: { "shippingAddress": "...", "paymentMethod": "COD" }
     */
    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(@RequestParam Long userId, @Valid @RequestBody PlaceOrderRequestDTO request) {
        try {
            OrderResponseDTO created = orderService.placeOrder(userId, request);
            return ResponseEntity.created(URI.create("/api/orders/" + created.getId())).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to place order", "details", ex.getMessage()));
        }
    }

    /**
     * Get order by id
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        try {
            OrderResponseDTO dto = orderService.getOrderById(id);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to fetch order", "details", ex.getMessage()));
        }
    }

    /**
     * List orders.
     * - Admin can call GET /api/orders (no params) to get all orders.
     * - User can call GET /api/orders?userId=1 to get their orders.
     */
    @GetMapping
    public ResponseEntity<?> listOrders(@RequestParam(required = false) Long userId) {
        try {
            if (userId != null) {
                List<OrderResponseDTO> list = orderService.getOrdersByUserId(userId);
                return ResponseEntity.ok(list);
            } else {
                List<OrderResponseDTO> list = orderService.getAllOrders();
                return ResponseEntity.ok(list);
            }
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to list orders", "details", ex.getMessage()));
        }
    }

    /**
     * Admin: update order status
     * PUT /api/orders/{id}/status
     * Body: { "status": "SHIPPED" }
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String status = body.get("status");
            if (status == null || status.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "status is required"));
            }
            OrderResponseDTO updated = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to update status", "details", ex.getMessage()));
        }
    }

    /**
     * Payment callback: mark order as PAID (used by Payment module).
     * PUT /api/orders/{id}/mark-paid
     */
    @PutMapping("/{id}/mark-paid")
    public ResponseEntity<?> markPaid(@PathVariable Long id) {
        try {
            OrderResponseDTO updated = orderService.markPaymentPaid(id);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to mark paid", "details", ex.getMessage()));
        }
    }
}

