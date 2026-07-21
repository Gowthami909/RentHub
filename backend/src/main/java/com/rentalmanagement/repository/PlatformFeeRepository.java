package com.rentalmanagement.repository;

import com.rentalmanagement.constant.PaymentStatus;
import com.rentalmanagement.entity.PlatformFee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlatformFeeRepository extends JpaRepository<PlatformFee, Long> {
    Optional<PlatformFee> findByProviderIdAndBillingMonth(Long providerId, String billingMonth);
    Page<PlatformFee> findByProviderId(Long providerId, Pageable pageable);
    List<PlatformFee> findByStatus(PaymentStatus status);

    @Query("SELECT SUM(p.amount) FROM PlatformFee p WHERE p.status = 'COMPLETED'")
    Double getTotalPlatformFeeCollected();
}
