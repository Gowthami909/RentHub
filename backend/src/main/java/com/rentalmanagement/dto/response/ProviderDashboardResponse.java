package com.rentalmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProviderDashboardResponse {
    private long totalAssets;
    private long activeRentals;
    private long completedRentals;
    private long pendingRequests;
    private double totalEarnings;
    private double monthlyEarnings;
    private boolean subscriptionActive;
    private Map<String, Double> monthlyIncome;
}
