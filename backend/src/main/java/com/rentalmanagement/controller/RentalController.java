package com.rentalmanagement.controller;

import com.rentalmanagement.constant.AppConstants;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.dto.response.RentalResponse;
import com.rentalmanagement.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(AppConstants.RENTAL_API)
@Tag(name = "Rentals", description = "Rental management APIs")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get rental by ID")
    public ResponseEntity<RentalResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(rentalService.getById(id));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get my rentals")
    public ResponseEntity<PageResponse<RentalResponse>> getMyRentals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(rentalService.getMyRentals(page, size, status));
    }

    @GetMapping("/provider")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Get provider rentals")
    public ResponseEntity<PageResponse<RentalResponse>> getProviderRentals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(rentalService.getProviderRentals(page, size, status));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all rentals (Admin)")
    public ResponseEntity<PageResponse<RentalResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(rentalService.getAllRentals(page, size));
    }

    @PatchMapping("/{id}/return")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Return asset")
    public ResponseEntity<RentalResponse> returnAsset(@PathVariable Long id,
                                                       @RequestParam(required = false) String note) {
        return ResponseEntity.ok(rentalService.returnAsset(id, note));
    }

    @PatchMapping("/{id}/confirm-return")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Confirm asset return")
    public ResponseEntity<RentalResponse> confirmReturn(@PathVariable Long id) {
        return ResponseEntity.ok(rentalService.confirmReturn(id));
    }
}
