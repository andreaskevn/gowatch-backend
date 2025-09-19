package com.gowatch.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private String order_id;
    private String payment_type;
}
