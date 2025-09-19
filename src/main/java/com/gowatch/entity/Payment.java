package com.gowatch.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
//@Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long payment_id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false, unique = true)
    private String transactionId;

    @Column(nullable = false)
    private Integer price;

    @Column(nullable = false)
    private String payment_type;

    @Column(nullable = false)
    private String payment_status;

    @Column(nullable = false)
    private LocalDateTime paid_at;

    @Column(nullable = false)
    private LocalDateTime gross_amount;
}
