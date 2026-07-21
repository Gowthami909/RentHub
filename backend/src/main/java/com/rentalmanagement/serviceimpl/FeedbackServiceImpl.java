package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.constant.RentalStatus;
import com.rentalmanagement.dto.request.FeedbackRequest;
import com.rentalmanagement.dto.response.FeedbackResponse;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.exception.UnauthorizedException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.service.FeedbackService;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final RentalRepository rentalRepository;
    private final AssetRepository assetRepository;
    private final CustomerRepository customerRepository;
    private final SecurityUtil securityUtil;

    public FeedbackServiceImpl(FeedbackRepository feedbackRepository, RentalRepository rentalRepository,
                               AssetRepository assetRepository, CustomerRepository customerRepository,
                               SecurityUtil securityUtil) {
        this.feedbackRepository = feedbackRepository;
        this.rentalRepository = rentalRepository;
        this.assetRepository = assetRepository;
        this.customerRepository = customerRepository;
        this.securityUtil = securityUtil;
    }

    @Override
    public FeedbackResponse create(FeedbackRequest request) {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Rental rental = rentalRepository.findById(request.getRentalId())
            .orElseThrow(() -> new ResourceNotFoundException("Rental", "id", request.getRentalId()));

        if (!rental.getCustomer().getId().equals(customer.getId()))
            throw new UnauthorizedException("Not authorized to review this rental");
        if (rental.getStatus() != RentalStatus.COMPLETED)
            throw new BadRequestException("Can only review completed rentals");
        if (feedbackRepository.existsByCustomerIdAndRentalId(customer.getId(), rental.getId()))
            throw new BadRequestException("You have already reviewed this rental");

        Asset asset = assetRepository.findById(request.getAssetId())
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", request.getAssetId()));

        Feedback feedback = Feedback.builder()
            .customer(customer).asset(asset).rental(rental)
            .rating(request.getRating()).review(request.getReview()).build();
        feedback = feedbackRepository.save(feedback);

        // Update asset average rating
        Double avg = feedbackRepository.getAverageRatingByAssetId(asset.getId());
        long count = feedbackRepository.countByAssetId(asset.getId());
        asset.setAverageRating(avg != null ? avg : 0.0);
        asset.setTotalReviews((int) count);
        assetRepository.save(asset);

        return toResponse(feedback);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FeedbackResponse> getByAsset(Long assetId, int page, int size) {
        Page<Feedback> feedbackPage = feedbackRepository.findByAssetId(
            assetId, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return PageResponse.<FeedbackResponse>builder()
            .content(feedbackPage.getContent().stream().map(this::toResponse).toList())
            .pageNo(page).pageSize(size)
            .totalElements(feedbackPage.getTotalElements())
            .totalPages(feedbackPage.getTotalPages())
            .last(feedbackPage.isLast()).build();
    }

    @Override
    public void delete(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Feedback", "id", id));
        Long userId = securityUtil.getCurrentUserId();
        boolean isAdmin = securityUtil.getCurrentUser().getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = feedback.getCustomer().getUser().getId().equals(userId);
        if (!isAdmin && !isOwner) throw new UnauthorizedException("Not authorized to delete this feedback");
        feedbackRepository.delete(feedback);

        // Recalculate asset rating
        Asset asset = feedback.getAsset();
        Double avg = feedbackRepository.getAverageRatingByAssetId(asset.getId());
        long count = feedbackRepository.countByAssetId(asset.getId());
        asset.setAverageRating(avg != null ? avg : 0.0);
        asset.setTotalReviews((int) count);
        assetRepository.save(asset);
    }

    private FeedbackResponse toResponse(Feedback f) {
        return FeedbackResponse.builder()
            .id(f.getId()).assetId(f.getAsset().getId()).assetName(f.getAsset().getName())
            .customerId(f.getCustomer().getId())
            .customerName(f.getCustomer().getUser().getFullName())
            .customerProfilePicture(f.getCustomer().getUser().getProfilePicture())
            .rating(f.getRating()).review(f.getReview())
            .createdAt(f.getCreatedAt()).build();
    }
}
