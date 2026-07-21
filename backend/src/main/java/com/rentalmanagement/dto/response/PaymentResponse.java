package com.rentalmanagement.dto.response;

import com.rentalmanagement.constant.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private Long rentalId;
    private String transactionId;
    private double rentalAmount;
    private double securityDeposit;
    private double platformFee;
    private double totalAmount;
    private PaymentStatus status;
    private String paymentMethod;
    private LocalDateTime createdAt;
}
