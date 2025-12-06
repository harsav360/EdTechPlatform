package com.edtech.edtechplatform.dtos;

import lombok.Data;

@Data
public class PaymentEmailRequestDto {
    private String orderId;
    private String paymentId;
    private double amount;
}

