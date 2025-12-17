package com.fidhran.ecommerce.service;

import com.fidhran.ecommerce.dto.OrderResponseDTO;
import com.fidhran.ecommerce.dto.PlaceOrderRequestDTO;
import com.fidhran.ecommerce.entity.Order;

import java.util.List;

public interface OrderService {
    OrderResponseDTO placeOrder(Long userId, PlaceOrderRequestDTO request);
    OrderResponseDTO getOrderById(Long id);
    List<OrderResponseDTO> getOrdersByUserId(Long userId);
    List<OrderResponseDTO> getAllOrders();
    OrderResponseDTO updateOrderStatus(Long orderId, String status); // admin
    OrderResponseDTO markPaymentPaid(Long orderId); // used by payment module (Phase 6)
}

