package com.rentalmanagement.dto.request;

import com.rentalmanagement.constant.AssetCondition;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AssetRequest {

    @NotBlank(message = "Asset name is required")
    @Size(min = 2, max = 150)
    private String name;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 2000)
    private String description;

    @Size(max = 2000)
    private String specifications;

    @NotNull(message = "Condition is required")
    private AssetCondition condition;

    @NotNull(message = "Price per day is required")
    @DecimalMin(value = "1.0", message = "Price per day must be at least 1")
    private Double pricePerDay;

    @NotNull(message = "Security deposit is required")
    @DecimalMin(value = "0.0", message = "Security deposit cannot be negative")
    private Double securityDeposit;

    @NotBlank(message = "Location is required")
    @Size(max = 200)
    private String location;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity = 1;

    private boolean available = true;
}
