package com.fidhran.ecommerce.service;

import com.fidhran.ecommerce.dto.CartItemRequestDTO;
import com.fidhran.ecommerce.dto.CartResponseDTO;

public interface CartService {

    /**
     * Get or create cart for user
     */
    CartResponseDTO getCartByUserId(Long userId);

    /**
     * Add a product to user's cart (increments qty if product already exists)
     */
    CartResponseDTO addToCart(Long userId, CartItemRequestDTO request);

    /**
     * Update quantity of an existing cart item
     */
    CartResponseDTO updateCartItem(Long userId, Long cartItemId, Integer quantity);

    /**
     * Remove an item from cart
     */
    CartResponseDTO removeCartItem(Long userId, Long cartItemId);

    /**
     * Clear the cart
     */
    CartResponseDTO clearCart(Long userId);
}

