package com.rentalmanagement.repository;

import com.rentalmanagement.constant.RentalStatus;
import com.rentalmanagement.entity.RentalRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {

    Page<RentalRequest> findByCustomerId(Long customerId, Pageable pageable);

    Page<RentalRequest> findByProviderId(Long providerId, Pageable pageable);

    Page<RentalRequest> findByProviderIdAndStatus(Long providerId, RentalStatus status, Pageable pageable);

    Page<RentalRequest> findByCustomerIdAndStatus(Long customerId, RentalStatus status, Pageable pageable);

    List<RentalRequest> findByAssetIdAndStatus(Long assetId, RentalStatus status);

    long countByStatus(RentalStatus status);
}
