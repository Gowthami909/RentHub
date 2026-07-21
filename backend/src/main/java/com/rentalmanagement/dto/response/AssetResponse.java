package com.rentalmanagement.dto.response;

import com.rentalmanagement.constant.AssetCondition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AssetResponse {
    private Long id;
    private String name;
    private String description;
    private String specifications;
    private AssetCondition condition;
    private double pricePerDay;
    private double securityDeposit;
    private String location;
    private boolean available;
    private int quantity;
    private double averageRating;
    private int totalReviews;
    private CategoryResponse category;
    private ProviderSummaryResponse provider;
    private List<String> imageUrls;
    private String primaryImageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
