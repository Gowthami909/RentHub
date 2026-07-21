package com.rentalmanagement.service;

import com.rentalmanagement.dto.request.AssetRequest;
import com.rentalmanagement.dto.response.AssetResponse;
import com.rentalmanagement.dto.response.PageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AssetService {
    AssetResponse create(AssetRequest request, List<MultipartFile> images);
    AssetResponse update(Long id, AssetRequest request);
    AssetResponse getById(Long id);
    PageResponse<AssetResponse> getAll(int page, int size, String sortBy, String sortDir);
    PageResponse<AssetResponse> search(String name, Long categoryId, String location,
                                       Double minPrice, Double maxPrice,
                                       int page, int size, String sortBy, String sortDir);
    PageResponse<AssetResponse> getByProvider(Long providerId, int page, int size);
    PageResponse<AssetResponse> getMyAssets(int page, int size);
    void addImages(Long assetId, List<MultipartFile> images);
    void deleteImage(Long assetId, Long imageId);
    void delete(Long id);
    void toggleAvailability(Long id);
}
