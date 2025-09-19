package com.gowatch.service;

import com.gowatch.entity.Order;
import com.gowatch.entity.Payment;
import com.gowatch.repository.OrderRepository;
import com.gowatch.repository.PaymentRepository;

import com.gowatch.dto.PaymentRequest;
import com.gowatch.dto.PaymentResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentResponse processPayment(PaymentRequest request) {
        Order order = orderRepository.findById(request.getOrder_id().toString())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String transactionId = "MIDTRANS-" + System.currentTimeMillis();

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPrice(order.getTotal_amount());
        payment.setTransactionId(transactionId);
        payment.setPayment_status("SUCCESS");
        payment.setPaid_at(LocalDateTime.now());
        payment.setPayment_type(request.getPayment_type());

        Payment savedPayment = paymentRepository.save(payment);

        return new PaymentResponse(
                savedPayment.getPayment_id(),
                savedPayment.getOrder().getOrder_id(),
                savedPayment.getTransactionId(),
                savedPayment.getPayment_type(),
                savedPayment.getPayment_status(),
                savedPayment.getPrice(),
                savedPayment.getPaid_at()
        );
    }
}
