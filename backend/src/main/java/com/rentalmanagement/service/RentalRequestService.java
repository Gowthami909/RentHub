package com.rentalmanagement.service;

import com.rentalmanagement.dto.request.RentalRequestDto;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.dto.response.RentalRequestResponse;

public interface RentalRequestService {
    RentalRequestResponse create(RentalRequestDto request);
    RentalRequestResponse approve(Long id, String providerNote);
    RentalRequestResponse reject(Long id, String providerNote);
    RentalRequestResponse cancel(Long id);
    RentalRequestResponse getById(Long id);
    PageResponse<RentalRequestResponse> getMyRequests(int page, int size);
    PageResponse<RentalRequestResponse> getProviderRequests(int page, int size, String status);
    PageResponse<RentalRequestResponse> getAllRequests(int page, int size);
}
