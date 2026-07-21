package com.rentalmanagement.service;

import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.dto.response.RentalResponse;
import com.rentalmanagement.entity.RentalRequest;

public interface RentalService {
    RentalResponse createFromRequest(RentalRequest rentalRequest);
    RentalResponse getById(Long id);
    PageResponse<RentalResponse> getMyRentals(int page, int size, String status);
    PageResponse<RentalResponse> getProviderRentals(int page, int size, String status);
    PageResponse<RentalResponse> getAllRentals(int page, int size);
    RentalResponse returnAsset(Long id, String returnNote);
    RentalResponse confirmReturn(Long id);
}
