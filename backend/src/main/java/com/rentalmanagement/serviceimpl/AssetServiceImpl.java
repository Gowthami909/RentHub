package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.dto.request.AssetRequest;
import com.rentalmanagement.dto.response.*;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.exception.UnauthorizedException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.service.AssetService;
import com.rentalmanagement.util.FileStorageUtil;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@Transactional
public class AssetServiceImpl implements AssetService {

    private final AssetRepository assetRepository;
    private final CategoryRepository categoryRepository;
    private final ProviderRepository providerRepository;
    private final FeedbackRepository feedbackRepository;
    private final FileStorageUtil fileStorageUtil;
    private final SecurityUtil securityUtil;

    public AssetServiceImpl(AssetRepository assetRepository, CategoryRepository categoryRepository,
                            ProviderRepository providerRepository, FeedbackRepository feedbackRepository,
                            FileStorageUtil fileStorageUtil, SecurityUtil securityUtil) {
        this.assetRepository = assetRepository;
        this.categoryRepository = categoryRepository;
        this.providerRepository = providerRepository;
        this.feedbackRepository = feedbackRepository;
        this.fileStorageUtil = fileStorageUtil;
        this.securityUtil = securityUtil;
    }

    @Override
    public AssetResponse create(AssetRequest request, List<MultipartFile> images) {
        Long userId = securityUtil.getCurrentUserId();
        Provider provider = providerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found"));
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Asset asset = Asset.builder()
            .name(request.getName()).description(request.getDescription())
            .specifications(request.getSpecifications()).condition(request.getCondition())
            .pricePerDay(request.getPricePerDay()).securityDeposit(request.getSecurityDeposit())
            .location(request.getLocation()).available(request.isAvailable())
            .quantity(request.getQuantity()).category(category).provider(provider).build();

        asset = assetRepository.save(asset);

        if (images != null && !images.isEmpty()) {
            boolean first = true;
            for (MultipartFile file : images) {
                String url = fileStorageUtil.storeFile(file, "assets");
                AssetImage img = AssetImage.builder().imageUrl(url).primary(first).asset(asset).build();
                asset.getImages().add(img);
                first = false;
            }
            asset = assetRepository.save(asset);
        }
        return toResponse(asset);
    }

    @Override
    public AssetResponse update(Long id, AssetRequest request) {
        Asset asset = findAndAuthorize(id);
        Category category = categoryRepository.findById(request.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        asset.setName(request.getName());
        asset.setDescription(request.getDescription());
        asset.setSpecifications(request.getSpecifications());
        asset.setCondition(request.getCondition());
        asset.setPricePerDay(request.getPricePerDay());
        asset.setSecurityDeposit(request.getSecurityDeposit());
        asset.setLocation(request.getLocation());
        asset.setAvailable(request.isAvailable());
        asset.setQuantity(request.getQuantity());
        asset.setCategory(category);
        return toResponse(assetRepository.save(asset));
    }

    @Override
    @Transactional(readOnly = true)
    public AssetResponse getById(Long id) {
        return toResponse(assetRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AssetResponse> getAll(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Page<Asset> assetPage = assetRepository.findAll(PageRequest.of(page, size, sort));
        return toPageResponse(assetPage, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AssetResponse> search(String name, Long categoryId, String location,
                                               Double minPrice, Double maxPrice,
                                               int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Page<Asset> assetPage = assetRepository.searchAssets(name, categoryId, location, minPrice, maxPrice,
            PageRequest.of(page, size, sort));
        return toPageResponse(assetPage, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AssetResponse> getByProvider(Long providerId, int page, int size) {
        Page<Asset> assetPage = assetRepository.findByProviderId(providerId, PageRequest.of(page, size));
        return toPageResponse(assetPage, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AssetResponse> getMyAssets(int page, int size) {
        Long userId = securityUtil.getCurrentUserId();
        Provider provider = providerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found"));
        return getByProvider(provider.getId(), page, size);
    }

    @Override
    public void addImages(Long assetId, List<MultipartFile> images) {
        Asset asset = findAndAuthorize(assetId);
        if (images == null || images.isEmpty()) throw new BadRequestException("No images provided");
        boolean hasPrimary = asset.getImages().stream().anyMatch(AssetImage::isPrimary);
        boolean first = !hasPrimary;
        for (MultipartFile file : images) {
            String url = fileStorageUtil.storeFile(file, "assets");
            asset.getImages().add(AssetImage.builder().imageUrl(url).primary(first).asset(asset).build());
            first = false;
        }
        assetRepository.save(asset);
    }

    @Override
    public void deleteImage(Long assetId, Long imageId) {
        Asset asset = findAndAuthorize(assetId);
        AssetImage image = asset.getImages().stream()
            .filter(img -> img.getId().equals(imageId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Image", "id", imageId));
        fileStorageUtil.deleteFile(image.getImageUrl());
        asset.getImages().remove(image);
        assetRepository.save(asset);
    }

    @Override
    public void delete(Long id) {
        Asset asset = findAndAuthorize(id);
        asset.getImages().forEach(img -> fileStorageUtil.deleteFile(img.getImageUrl()));
        assetRepository.delete(asset);
    }

    @Override
    public void toggleAvailability(Long id) {
        Asset asset = findAndAuthorize(id);
        asset.setAvailable(!asset.isAvailable());
        assetRepository.save(asset);
    }

    private Asset findAndAuthorize(Long id) {
        Asset asset = assetRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", id));
        Long userId = securityUtil.getCurrentUserId();
        boolean isAdmin = securityUtil.getCurrentUser().getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && !asset.getProvider().getUser().getId().equals(userId))
            throw new UnauthorizedException("You are not authorized to modify this asset");
        return asset;
    }

    private PageResponse<AssetResponse> toPageResponse(Page<Asset> page, int pageNo, int size) {
        return PageResponse.<AssetResponse>builder()
            .content(page.getContent().stream().map(this::toResponse).toList())
            .pageNo(pageNo).pageSize(size)
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .last(page.isLast()).build();
    }

    AssetResponse toResponse(Asset a) {
        List<String> imageUrls = a.getImages().stream().map(AssetImage::getImageUrl).toList();
        String primaryUrl = a.getImages().stream().filter(AssetImage::isPrimary)
            .map(AssetImage::getImageUrl).findFirst().orElse(imageUrls.isEmpty() ? null : imageUrls.get(0));

        User providerUser = a.getProvider().getUser();
        Double avgRating = feedbackRepository.getAverageRatingByProviderId(a.getProvider().getId());

        ProviderSummaryResponse providerSummary = ProviderSummaryResponse.builder()
            .id(a.getProvider().getId()).userId(providerUser.getId())
            .fullName(providerUser.getFullName()).email(providerUser.getEmail())
            .phone(providerUser.getPhone()).profilePicture(providerUser.getProfilePicture())
            .businessName(a.getProvider().getBusinessName())
            .city(a.getProvider().getCity()).state(a.getProvider().getState())
            .subscriptionActive(a.getProvider().isSubscriptionActive())
            .averageRating(avgRating != null ? avgRating : 0.0).build();

        CategoryResponse categoryResponse = CategoryResponse.builder()
            .id(a.getCategory().getId()).name(a.getCategory().getName())
            .description(a.getCategory().getDescription()).iconUrl(a.getCategory().getIconUrl())
            .active(a.getCategory().isActive()).build();

        return AssetResponse.builder()
            .id(a.getId()).name(a.getName()).description(a.getDescription())
            .specifications(a.getSpecifications()).condition(a.getCondition())
            .pricePerDay(a.getPricePerDay()).securityDeposit(a.getSecurityDeposit())
            .location(a.getLocation()).available(a.isAvailable()).quantity(a.getQuantity())
            .averageRating(a.getAverageRating()).totalReviews(a.getTotalReviews())
            .category(categoryResponse).provider(providerSummary)
            .imageUrls(imageUrls).primaryImageUrl(primaryUrl)
            .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt()).build();
    }
}
