package com.rentalmanagement.repository;

import com.rentalmanagement.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByRentalId(Long rentalId);
    Page<Payment> findByCustomerId(Long customerId, Pageable pageable);
    List<Payment> findByCustomerId(Long customerId);
}
