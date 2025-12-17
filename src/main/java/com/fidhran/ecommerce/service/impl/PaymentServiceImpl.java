package com.fidhran.ecommerce.service.impl;

import com.fidhran.ecommerce.dto.PaymentRequestDTO;
import com.fidhran.ecommerce.dto.PaymentResponseDTO;
import com.fidhran.ecommerce.entity.Order;
import com.fidhran.ecommerce.entity.Payment;
import com.fidhran.ecommerce.repository.OrderRepository;
import com.fidhran.ecommerce.repository.PaymentRepository;
import com.fidhran.ecommerce.service.OrderService;
import com.fidhran.ecommerce.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              OrderRepository orderRepository,
                              OrderService orderService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @Override
    public PaymentResponseDTO processPayment(PaymentRequestDTO request) {
        // validate order
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + request.getOrderId()));

        // validate amount matches order total (dummy rule)
        if (order.getTotalAmount() == null) {
            throw new IllegalArgumentException("Order total amount is unavailable for order: " + order.getId());
        }
        if (request.getAmount().compareTo(order.getTotalAmount()) != 0) {
            throw new IllegalArgumentException("Payment amount does not match order total. expected="
                    + order.getTotalAmount() + " provided=" + request.getAmount());
        }

        // create payment record (initiated)
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(request.getMethod() != null ? request.getMethod() : "UNKNOWN");
        payment.setTransactionId(request.getTransactionId());
        payment.setAmount(request.getAmount());
        payment.setStatus(Payment.Status.INITIATED);

        Payment saved = paymentRepository.save(payment);

        // Dummy processing: always succeed in this module
        saved.setStatus(Payment.Status.SUCCESS);
        saved = paymentRepository.save(saved);

        // mark order as PAID via OrderService (this will update order.paymentStatus)
        orderService.markPaymentPaid(order.getId());

        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponseDTO getPaymentById(Long id) {
        Payment p = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + id));
        return toDto(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDTO> getPaymentsByOrderId(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        return paymentRepository.findByOrder(order).stream().map(this::toDto).collect(Collectors.toList());
    }

    private PaymentResponseDTO toDto(Payment p) {
        PaymentResponseDTO dto = new PaymentResponseDTO();
        dto.setId(p.getId());
        dto.setOrderId(p.getOrder() != null ? p.getOrder().getId() : null);
        dto.setMethod(p.getMethod());
        dto.setTransactionId(p.getTransactionId());
        dto.setAmount(p.getAmount());
        dto.setStatus(p.getStatus().name());
        dto.setCreatedAt(p.getCreatedAt());
        return dto;
    }
}
