package com.rentalmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CustomerDashboardResponse {
    private long activeRentals;
    private long completedRentals;
    private long pendingRequests;
    private long wishlistCount;
    private double totalSpent;
}
