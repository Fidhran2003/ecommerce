package com.fidhran.ecommerce.service;

import com.fidhran.ecommerce.dto.PaymentRequestDTO;
import com.fidhran.ecommerce.dto.PaymentResponseDTO;

import java.util.List;

public interface PaymentService {

    /**
     * Process a payment (dummy): validate amount and mark order PAID.
     */
    PaymentResponseDTO processPayment(PaymentRequestDTO request);

    PaymentResponseDTO getPaymentById(Long id);

    List<PaymentResponseDTO> getPaymentsByOrderId(Long orderId);
}
