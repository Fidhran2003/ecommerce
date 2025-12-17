package com.fidhran.ecommerce.controller;

import com.fidhran.ecommerce.dto.CartItemRequestDTO;
import com.fidhran.ecommerce.dto.CartResponseDTO;
import com.fidhran.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Get cart for user
     * Example: GET /api/cart?userId=1
     */
    @GetMapping
    public ResponseEntity<?> getCart(@RequestParam Long userId) {
        try {
            CartResponseDTO dto = cartService.getCartByUserId(userId);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to fetch cart", "details", ex.getMessage()));
        }
    }

    /**
     * Add product to cart
     * POST /api/cart/add?userId=1
     * Body: { "productId": 10, "quantity": 2 }
     */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestParam Long userId, @Valid @RequestBody CartItemRequestDTO request) {
        try {
            CartResponseDTO dto = cartService.addToCart(userId, request);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to add to cart", "details", ex.getMessage()));
        }
    }

    /**
     * Update cart item quantity
     * PUT /api/cart/item/{cartItemId}?userId=1
     * Body: { "quantity": 3 }  (we use a simple field in body)
     */
    @PutMapping("/item/{cartItemId}")
    public ResponseEntity<?> updateCartItem(@RequestParam Long userId,
                                            @PathVariable Long cartItemId,
                                            @RequestBody Map<String, Integer> body) {
        try {
            Integer quantity = body.get("quantity");
            if (quantity == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "quantity is required in body"));
            }
            CartResponseDTO dto = cartService.updateCartItem(userId, cartItemId, quantity);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to update cart item", "details", ex.getMessage()));
        }
    }

    /**
     * Remove cart item
     * DELETE /api/cart/item/{cartItemId}?userId=1
     */
    @DeleteMapping("/item/{cartItemId}")
    public ResponseEntity<?> removeCartItem(@RequestParam Long userId, @PathVariable Long cartItemId) {
        try {
            CartResponseDTO dto = cartService.removeCartItem(userId, cartItemId);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to remove cart item", "details", ex.getMessage()));
        }
    }

    /**
     * Clear cart
     * DELETE /api/cart/clear?userId=1
     */
    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(@RequestParam Long userId) {
        try {
            CartResponseDTO dto = cartService.clearCart(userId);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to clear cart", "details", ex.getMessage()));
        }
    }
}

