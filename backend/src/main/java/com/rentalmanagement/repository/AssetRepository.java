package com.rentalmanagement.repository;

import com.rentalmanagement.entity.Asset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    Page<Asset> findByProviderId(Long providerId, Pageable pageable);

    List<Asset> findByProviderId(Long providerId);

    Page<Asset> findByCategoryId(Long categoryId, Pageable pageable);

    @Query("SELECT a FROM Asset a WHERE a.available = true AND " +
           "(:name IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:categoryId IS NULL OR a.category.id = :categoryId) AND " +
           "(:location IS NULL OR LOWER(a.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:minPrice IS NULL OR a.pricePerDay >= :minPrice) AND " +
           "(:maxPrice IS NULL OR a.pricePerDay <= :maxPrice)")
    Page<Asset> searchAssets(
        @Param("name") String name,
        @Param("categoryId") Long categoryId,
        @Param("location") String location,
        @Param("minPrice") Double minPrice,
        @Param("maxPrice") Double maxPrice,
        Pageable pageable
    );

    long countByProviderId(Long providerId);

    long countByCategoryId(Long categoryId);
}
