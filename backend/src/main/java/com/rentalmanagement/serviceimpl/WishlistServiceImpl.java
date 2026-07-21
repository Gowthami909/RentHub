package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.dto.response.ApiResponse;
import com.rentalmanagement.dto.response.AssetResponse;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.service.WishlistService;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final AssetRepository assetRepository;
    private final CustomerRepository customerRepository;
    private final AssetServiceImpl assetServiceImpl;
    private final SecurityUtil securityUtil;

    public WishlistServiceImpl(WishlistRepository wishlistRepository, AssetRepository assetRepository,
                               CustomerRepository customerRepository, AssetServiceImpl assetServiceImpl,
                               SecurityUtil securityUtil) {
        this.wishlistRepository = wishlistRepository;
        this.assetRepository = assetRepository;
        this.customerRepository = customerRepository;
        this.assetServiceImpl = assetServiceImpl;
        this.securityUtil = securityUtil;
    }

    @Override
    public ApiResponse<Void> add(Long assetId) {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId));
        if (wishlistRepository.existsByCustomerIdAndAssetId(customer.getId(), assetId))
            throw new BadRequestException("Asset already in wishlist");
        wishlistRepository.save(Wishlist.builder().customer(customer).asset(asset).build());
        return ApiResponse.success("Asset added to wishlist");
    }

    @Override
    public ApiResponse<Void> remove(Long assetId) {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        if (!wishlistRepository.existsByCustomerIdAndAssetId(customer.getId(), assetId))
            throw new ResourceNotFoundException("Asset not found in wishlist");
        wishlistRepository.deleteByCustomerIdAndAssetId(customer.getId(), assetId);
        return ApiResponse.success("Asset removed from wishlist");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetResponse> getMyWishlist() {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        return wishlistRepository.findByCustomerId(customer.getId()).stream()
            .map(w -> assetServiceImpl.toResponse(w.getAsset())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isWishlisted(Long assetId) {
        Long userId = securityUtil.getCurrentUserId();
        return customerRepository.findByUserId(userId)
            .map(c -> wishlistRepository.existsByCustomerIdAndAssetId(c.getId(), assetId))
            .orElse(false);
    }
}
