package com.gowatch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gowatch.entity.Payment;
import com.gowatch.entity.Order;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository <Payment, Long> {
    Optional<Payment> findByOrder(Order order);
    Optional<Payment> findByTransactionId(String transactionId);
}
