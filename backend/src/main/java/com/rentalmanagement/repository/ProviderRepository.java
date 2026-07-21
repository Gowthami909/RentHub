package com.rentalmanagement.repository;

import com.rentalmanagement.entity.Provider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProviderRepository extends JpaRepository<Provider, Long> {
    Optional<Provider> findByUserId(Long userId);
    boolean existsByUserId(Long userId);

    @Query("SELECT COUNT(p) FROM Provider p WHERE p.subscriptionActive = true")
    long countActiveSubscriptions();

    List<Provider> findBySubscriptionActive(boolean active);
}
