package com.rentalmanagement.dto.response;

import com.rentalmanagement.constant.RentalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RentalRequestResponse {
    private Long id;
    private CustomerResponse customer;
    private AssetResponse asset;
    private ProviderSummaryResponse provider;
    private LocalDate startDate;
    private LocalDate endDate;
    private int rentalDays;
    private double totalAmount;
    private double securityDeposit;
    private RentalStatus status;
    private String customerNote;
    private String providerNote;
    private LocalDateTime createdAt;
}
