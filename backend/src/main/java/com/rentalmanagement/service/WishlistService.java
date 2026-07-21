package com.rentalmanagement.service;

import com.rentalmanagement.dto.response.AssetResponse;
import com.rentalmanagement.dto.response.ApiResponse;

import java.util.List;

public interface WishlistService {
    ApiResponse<Void> add(Long assetId);
    ApiResponse<Void> remove(Long assetId);
    List<AssetResponse> getMyWishlist();
    boolean isWishlisted(Long assetId);
}
