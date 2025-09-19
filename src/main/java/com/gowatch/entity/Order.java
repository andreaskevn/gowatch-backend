package com.gowatch.entity;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Time;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import com.gowatch.entity.User;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
//@Builder

public class Order {
    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private String order_id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer total_amount;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDateTime created_at;

    @Column
    private String snap_token;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderDetail> orderDetails = new ArrayList<>();
}
