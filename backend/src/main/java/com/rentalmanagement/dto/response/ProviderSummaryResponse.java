package com.rentalmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProviderSummaryResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String profilePicture;
    private String businessName;
    private String city;
    private String state;
    private boolean subscriptionActive;
    private double averageRating;
}
