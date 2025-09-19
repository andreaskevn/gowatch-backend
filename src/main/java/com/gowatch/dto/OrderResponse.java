package com.gowatch.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private String order_id;
    private Long user_id;
    private Integer total_amount;
    private String status;
    private LocalDateTime created_at;
    private String snap_token;
    private List<OrderDetailResponse> orderDetails;
}
