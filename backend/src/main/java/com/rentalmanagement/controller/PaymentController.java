package com.rentalmanagement.controller;

import com.rentalmanagement.constant.AppConstants;
import com.rentalmanagement.dto.request.PaymentRequest;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.dto.response.PaymentResponse;
import com.rentalmanagement.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(AppConstants.PAYMENT_API)
@Tag(name = "Payments", description = "Payment management APIs")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Process payment")
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.processPayment(request));
    }

    @GetMapping("/rental/{rentalId}")
    @Operation(summary = "Get payment by rental ID")
    public ResponseEntity<PaymentResponse> getByRentalId(@PathVariable Long rentalId) {
        return ResponseEntity.ok(paymentService.getByRentalId(rentalId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my payments")
    public ResponseEntity<PageResponse<PaymentResponse>> getMyPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(paymentService.getMyPayments(page, size));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all payments (Admin)")
    public ResponseEntity<PageResponse<PaymentResponse>> getAllPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(paymentService.getAllPayments(page, size));
    }

    @PostMapping("/platform-fee/{providerId}")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Pay platform fee")
    public ResponseEntity<PaymentResponse> payPlatformFee(@PathVariable Long providerId,
                                                           @RequestParam String billingMonth) {
        return ResponseEntity.ok(paymentService.payPlatformFee(providerId, billingMonth));
    }
}
