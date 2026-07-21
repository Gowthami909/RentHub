package com.rentalmanagement.dto.response;

import com.rentalmanagement.constant.RentalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RentalResponse {
    private Long id;
    private CustomerResponse customer;
    private AssetResponse asset;
    private ProviderSummaryResponse provider;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate dueDate;
    private int rentalDays;
    private double rentalAmount;
    private double securityDeposit;
    private double platformFee;
    private double totalAmount;
    private RentalStatus status;
    private LocalDateTime returnedAt;
    private String returnNote;
    private LocalDateTime createdAt;
}
