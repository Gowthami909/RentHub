package com.rentalmanagement.service;

import com.rentalmanagement.dto.request.PaymentRequest;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse processPayment(PaymentRequest request);
    PaymentResponse getByRentalId(Long rentalId);
    PageResponse<PaymentResponse> getMyPayments(int page, int size);
    PageResponse<PaymentResponse> getAllPayments(int page, int size);
    PaymentResponse payPlatformFee(Long providerId, String billingMonth);
}
