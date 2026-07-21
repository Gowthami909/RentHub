package com.rentalmanagement.repository;

import com.rentalmanagement.constant.RentalStatus;
import com.rentalmanagement.entity.Rental;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    Page<Rental> findByCustomerId(Long customerId, Pageable pageable);

    Page<Rental> findByProviderId(Long providerId, Pageable pageable);

    Page<Rental> findByCustomerIdAndStatus(Long customerId, RentalStatus status, Pageable pageable);

    Page<Rental> findByProviderIdAndStatus(Long providerId, RentalStatus status, Pageable pageable);

    List<Rental> findByStatusAndDueDateBefore(RentalStatus status, LocalDate date);

    long countByStatus(RentalStatus status);

    @Query("SELECT SUM(r.rentalAmount) FROM Rental r WHERE r.status = 'COMPLETED'")
    Double getTotalRevenue();

    @Query("SELECT SUM(r.platformFee) FROM Rental r WHERE r.status = 'COMPLETED'")
    Double getTotalPlatformRevenue();

    @Query("SELECT SUM(r.rentalAmount) FROM Rental r WHERE r.provider.id = :providerId AND r.status = 'COMPLETED'")
    Double getProviderTotalEarnings(@Param("providerId") Long providerId);

    @Query("SELECT MONTH(r.createdAt) as month, SUM(r.rentalAmount) as revenue FROM Rental r " +
           "WHERE YEAR(r.createdAt) = :year AND r.status = 'COMPLETED' GROUP BY MONTH(r.createdAt)")
    List<Object[]> getMonthlyRevenue(@Param("year") int year);

    @Query("SELECT MONTH(r.createdAt) as month, SUM(r.rentalAmount) as revenue FROM Rental r " +
           "WHERE r.provider.id = :providerId AND YEAR(r.createdAt) = :year AND r.status = 'COMPLETED' " +
           "GROUP BY MONTH(r.createdAt)")
    List<Object[]> getProviderMonthlyEarnings(@Param("providerId") Long providerId, @Param("year") int year);
}
