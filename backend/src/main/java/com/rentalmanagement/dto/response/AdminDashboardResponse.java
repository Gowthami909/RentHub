package com.rentalmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AdminDashboardResponse {
    private long totalProviders;
    private long totalCustomers;
    private long totalAssets;
    private long totalCategories;
    private long totalRentals;
    private long activeRentals;
    private long completedRentals;
    private long pendingRequests;
    private double totalRevenue;
    private double platformRevenue;
    private long activeSubscriptions;
    private Map<String, Double> monthlyRevenue;
}
