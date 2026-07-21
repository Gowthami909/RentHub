package com.rentalmanagement.controller;

import com.rentalmanagement.constant.AppConstants;
import com.rentalmanagement.dto.request.RentalRequestDto;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.dto.response.RentalRequestResponse;
import com.rentalmanagement.service.RentalRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(AppConstants.RENTAL_REQUEST_API)
@Tag(name = "Rental Requests", description = "Rental request management APIs")
public class RentalRequestController {

    private final RentalRequestService rentalRequestService;

    public RentalRequestController(RentalRequestService rentalRequestService) {
        this.rentalRequestService = rentalRequestService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create rental request")
    public ResponseEntity<RentalRequestResponse> create(@Valid @RequestBody RentalRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalRequestService.create(request));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Approve rental request")
    public ResponseEntity<RentalRequestResponse> approve(@PathVariable Long id,
                                                          @RequestParam(required = false) String note) {
        return ResponseEntity.ok(rentalRequestService.approve(id, note));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Reject rental request")
    public ResponseEntity<RentalRequestResponse> reject(@PathVariable Long id,
                                                         @RequestParam(required = false) String note) {
        return ResponseEntity.ok(rentalRequestService.reject(id, note));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('CUSTOMER','PROVIDER')")
    @Operation(summary = "Cancel rental request")
    public ResponseEntity<RentalRequestResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(rentalRequestService.cancel(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get rental request by ID")
    public ResponseEntity<RentalRequestResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(rentalRequestService.getById(id));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my rental requests")
    public ResponseEntity<PageResponse<RentalRequestResponse>> getMyRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(rentalRequestService.getMyRequests(page, size));
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Get provider rental requests")
    public ResponseEntity<PageResponse<RentalRequestResponse>> getProviderRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(rentalRequestService.getProviderRequests(page, size, status));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all rental requests (Admin)")
    public ResponseEntity<PageResponse<RentalRequestResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(rentalRequestService.getAllRequests(page, size));
    }
}
