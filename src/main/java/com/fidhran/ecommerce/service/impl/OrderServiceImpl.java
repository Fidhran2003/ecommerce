package com.fidhran.ecommerce.service.impl;

import com.fidhran.ecommerce.dto.OrderItemResponseDTO;
import com.fidhran.ecommerce.dto.OrderResponseDTO;
import com.fidhran.ecommerce.dto.PlaceOrderRequestDTO;
import com.fidhran.ecommerce.entity.*;
import com.fidhran.ecommerce.repository.*;
import com.fidhran.ecommerce.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            CartRepository cartRepository,
                            CartItemRepository cartItemRepository,
                            UserRepository userRepository,
                            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    /**
     * Place order by converting user's cart into an order.
     */
    @Override
    public OrderResponseDTO placeOrder(Long userId, PlaceOrderRequestDTO request) {

        // 1) validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // 2) validate cart
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Cart is empty for user: " + userId));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        // 3) build new Order
        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(request.getShippingAddress());
        order.setStatus(Order.Status.PENDING);
        order.setPaymentStatus(Order.PaymentStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;

        // 4) Convert each CartItem -> OrderItem and check stock
        for (CartItem cartItem : cart.getItems()) {

            Product product = productRepository.findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + cartItem.getProduct().getId()));

            // stock check
            if (product.getStock() != null && product.getStock() < cartItem.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getId());
            }

            // decrement stock
            Integer newStock = product.getStock() - cartItem.getQuantity();
            product.setStock(newStock);
            productRepository.save(product);

            // create OrderItem (do NOT save directly with repo)
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice());

            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            orderItem.setTotalPrice(itemTotal);

            // 🔴 IMPORTANT: bind both sides in memory only
            order.addItem(orderItem);   // this also does orderItem.setOrder(order);

            total = total.add(itemTotal);
        }

        order.setTotalAmount(total);

        // 5) SAVE ONLY ORDER – CascadeType.ALL on Order.items will persist orderItems too
        Order saved = orderRepository.save(order);

        // 6) clear cart (delete items + reset totals)
        cart.getItems().forEach(cartItemRepository::delete);
        cart.getItems().clear();

        // NOTE: use whatever field your Cart has: total / cartTotal
        // If your Cart has 'total' field:
        cart.setTotal(BigDecimal.ZERO);
        // If your Cart has 'cartTotal' instead, use:
        // cart.setCartTotal(BigDecimal.ZERO);

        cartRepository.save(cart);

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        return mapToDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrdersByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        List<Order> orders = orderRepository.findByUser(user);
        return orders.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public OrderResponseDTO updateOrderStatus(Long orderId, String statusStr) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        try {
            Order.Status status = Order.Status.valueOf(statusStr.trim().toUpperCase());
            order.setStatus(status);
            order.setUpdatedAt(java.time.Instant.now());
            Order saved = orderRepository.save(order);
            return mapToDto(saved);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid order status: " + statusStr);
        }
    }

    @Override
    public OrderResponseDTO markPaymentPaid(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setPaymentStatus(Order.PaymentStatus.PAID);
        order.setUpdatedAt(java.time.Instant.now());
        Order saved = orderRepository.save(order);
        return mapToDto(saved);
    }

    // mapping helper
    private OrderResponseDTO mapToDto(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setUserId(order.getUser() != null ? order.getUser().getId() : null);
        dto.setShippingAddress(order.getShippingAddress());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus().name());
        dto.setPaymentStatus(order.getPaymentStatus().name());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        for (OrderItem item : order.getItems()) {
            OrderItemResponseDTO itemDto = new OrderItemResponseDTO();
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
