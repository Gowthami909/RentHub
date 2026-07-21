package com.rentalmanagement.repository;

import com.rentalmanagement.entity.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Page<Feedback> findByAssetId(Long assetId, Pageable pageable);
    List<Feedback> findByCustomerId(Long customerId);
    Optional<Feedback> findByCustomerIdAndRentalId(Long customerId, Long rentalId);
    boolean existsByCustomerIdAndRentalId(Long customerId, Long rentalId);

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.asset.id = :assetId")
    Double getAverageRatingByAssetId(@Param("assetId") Long assetId);

    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.asset.id = :assetId")
    long countByAssetId(@Param("assetId") Long assetId);

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.asset.provider.id = :providerId")
    Double getAverageRatingByProviderId(@Param("providerId") Long providerId);
}
