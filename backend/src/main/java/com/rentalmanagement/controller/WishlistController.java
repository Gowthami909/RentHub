package com.rentalmanagement.controller;

import com.rentalmanagement.constant.AppConstants;
import com.rentalmanagement.dto.response.ApiResponse;
import com.rentalmanagement.dto.response.AssetResponse;
import com.rentalmanagement.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(AppConstants.WISHLIST_API)
@PreAuthorize("hasRole('CUSTOMER')")
@Tag(name = "Wishlist", description = "Wishlist management APIs")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @PostMapping("/{assetId}")
    @Operation(summary = "Add to wishlist")
    public ResponseEntity<ApiResponse<Void>> add(@PathVariable Long assetId) {
        return ResponseEntity.ok(wishlistService.add(assetId));
    }

    @DeleteMapping("/{assetId}")
    @Operation(summary = "Remove from wishlist")
    public ResponseEntity<ApiResponse<Void>> remove(@PathVariable Long assetId) {
        return ResponseEntity.ok(wishlistService.remove(assetId));
    }

    @GetMapping
    @Operation(summary = "Get my wishlist")
    public ResponseEntity<List<AssetResponse>> getMyWishlist() {
        return ResponseEntity.ok(wishlistService.getMyWishlist());
    }

    @GetMapping("/{assetId}/check")
    @Operation(summary = "Check if asset is wishlisted")
    public ResponseEntity<Boolean> isWishlisted(@PathVariable Long assetId) {
        return ResponseEntity.ok(wishlistService.isWishlisted(assetId));
    }
}
