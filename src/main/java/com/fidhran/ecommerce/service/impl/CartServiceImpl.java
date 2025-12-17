package com.fidhran.ecommerce.service.impl;

import com.fidhran.ecommerce.dto.CartItemRequestDTO;
import com.fidhran.ecommerce.dto.CartItemResponseDTO;
import com.fidhran.ecommerce.dto.CartResponseDTO;
import com.fidhran.ecommerce.entity.Cart;
import com.fidhran.ecommerce.entity.CartItem;
import com.fidhran.ecommerce.entity.Product;
import com.fidhran.ecommerce.entity.User;
import com.fidhran.ecommerce.repository.CartItemRepository;
import com.fidhran.ecommerce.repository.CartRepository;
import com.fidhran.ecommerce.repository.ProductRepository;
import com.fidhran.ecommerce.repository.UserRepository;
import com.fidhran.ecommerce.service.CartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartServiceImpl(CartRepository cartRepository,
                           CartItemRepository cartItemRepository,
                           UserRepository userRepository,
                           ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getCartByUserId(Long userId) {
        Cart cart = findOrCreateCartForUser(userId);
        return mapToDto(cart);
    }

    @Override
    public CartResponseDTO addToCart(Long userId, CartItemRequestDTO request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + request.getProductId()));

        if (product.getStock() != null && product.getStock() < request.getQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for product id: " + product.getId());
        }

        Cart cart = cartRepository.findByUser(user).orElseGet(() -> {
            Cart c = new Cart(user);
            return cartRepository.save(c);
        });

        // check if cart already has this product -> increment quantity
        Optional<CartItem> existingOpt = cart.getItems().stream()
                .filter(ci -> ci.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingOpt.isPresent()) {
            CartItem existing = existingOpt.get();
            existing.setQuantity(existing.getQuantity() + request.getQuantity());
            existing.recalcTotal();
            cartItemRepository.save(existing);
        } else {
            CartItem newItem = new CartItem(product, request.getQuantity());
            newItem.setCart(cart);
            cart.getItems().add(newItem);
            cartItemRepository.save(newItem);
        }

        recalcCartTotals(cart);
        cart.setUpdatedAt(java.time.Instant.now());
        cartRepository.save(cart);

        return mapToDto(cart);
    }

    @Override
    public CartResponseDTO updateCartItem(Long userId, Long cartItemId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be >= 1");
        }

        Cart cart = findOrCreateCartForUser(userId);

        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found: " + cartItemId));

        Product product = item.getProduct();
        if (product.getStock() != null && product.getStock() < quantity) {
            throw new IllegalArgumentException("Insufficient stock for product id: " + product.getId());
        }

        item.setQuantity(quantity);
        item.recalcTotal();
        cartItemRepository.save(item);

        recalcCartTotals(cart);
        cart.setUpdatedAt(java.time.Instant.now());
        cartRepository.save(cart);

        return mapToDto(cart);
    }

    @Override
    public CartResponseDTO removeCartItem(Long userId, Long cartItemId) {
        Cart cart = findOrCreateCartForUser(userId);

        CartItem item = cart.getItems().stream()
                .filter(ci -> ci.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found: " + cartItemId));

        cart.removeItem(item);
        cartItemRepository.delete(item);

        recalcCartTotals(cart);
        cart.setUpdatedAt(java.time.Instant.now());
        cartRepository.save(cart);

        return mapToDto(cart);
    }

    @Override
    public CartResponseDTO clearCart(Long userId) {
        Cart cart = findOrCreateCartForUser(userId);
        cart.getItems().forEach(cartItemRepository::delete);
        cart.getItems().clear();
        recalcCartTotals(cart);
        cart.setUpdatedAt(java.time.Instant.now());
        cartRepository.save(cart);
        return mapToDto(cart);
    }

    // --- Helpers ---

    private Cart findOrCreateCartForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart c = new Cart(user);
            return cartRepository.save(c);
        });
    }

    private void recalcCartTotals(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            item.recalcTotal();
            if (item.getTotalPrice() != null) {
                total = total.add(item.getTotalPrice());
            }
        }
        cart.setTotal(total);
    }

    private CartResponseDTO mapToDto(Cart cart) {
        CartResponseDTO dto = new CartResponseDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUser() != null ? cart.getUser().getId() : null);
        dto.setTotal(cart.getTotal());
        // map items
        for (CartItem item : cart.getItems()) {
            CartItemResponseDTO itemDto = new CartItemResponseDTO();
            itemDto.setId(item.getId());
            itemDto.setProductId(item.getProduct() != null ? item.getProduct().getId() : null);
            itemDto.setProductName(item.getProduct() != null ? item.getProduct().getName() : null);
            itemDto.setQuantity(item.getQuantity());
            itemDto.setUnitPrice(item.getUnitPrice());
            itemDto.setTotalPrice(item.getTotalPrice());
            dto.getItems().add(itemDto);
        }
        return dto;
    }
}

