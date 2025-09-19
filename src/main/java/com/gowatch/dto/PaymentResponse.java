package com.gowatch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class PaymentResponse {
    private Long payment_id;
    private String order_id;
    private String transactionId;
    private String payment_type;
    private String payment_status;
    private Integer gross_amount;
    private LocalDateTime paid_at;
}
