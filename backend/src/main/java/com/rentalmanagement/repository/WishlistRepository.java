package com.rentalmanagement.repository;

import com.rentalmanagement.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    List<Wishlist> findByCustomerId(Long customerId);
    Optional<Wishlist> findByCustomerIdAndAssetId(Long customerId, Long assetId);
    boolean existsByCustomerIdAndAssetId(Long customerId, Long assetId);
    void deleteByCustomerIdAndAssetId(Long customerId, Long assetId);
}
