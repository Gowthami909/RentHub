package com.rentalmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProviderResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String profilePicture;
    private String businessName;
    private String businessDescription;
    private String businessAddress;
    private String city;
    private String state;
    private String pincode;
    private boolean subscriptionActive;
    private LocalDateTime subscriptionExpiry;
    private double totalEarnings;
    private long totalAssets;
    private double averageRating;
    private LocalDateTime createdAt;
}
