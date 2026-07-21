package com.rentalmanagement.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100)
    private String fullName;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian phone number")
    private String phone;

    private String address;
    private String city;
    private String state;
    private String pincode;

    // Provider-specific
    private String businessName;
    private String businessDescription;
    private String businessAddress;
}
