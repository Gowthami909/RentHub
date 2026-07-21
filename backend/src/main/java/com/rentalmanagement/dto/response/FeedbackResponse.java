package com.rentalmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FeedbackResponse {
    private Long id;
    private Long assetId;
    private String assetName;
    private Long customerId;
    private String customerName;
    private String customerProfilePicture;
    private int rating;
    private String review;
    private LocalDateTime createdAt;
}
