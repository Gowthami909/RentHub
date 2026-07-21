package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.constant.NotificationType;
import com.rentalmanagement.constant.RentalStatus;
import com.rentalmanagement.dto.request.RentalRequestDto;
import com.rentalmanagement.dto.response.*;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.exception.UnauthorizedException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.service.NotificationService;
import com.rentalmanagement.service.RentalRequestService;
import com.rentalmanagement.service.RentalService;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class RentalRequestServiceImpl implements RentalRequestService {

    private final RentalRequestRepository rentalRequestRepository;
    private final AssetRepository assetRepository;
    private final CustomerRepository customerRepository;
    private final ProviderRepository providerRepository;
    private final NotificationService notificationService;
    private final RentalService rentalService;
    private final AssetServiceImpl assetServiceImpl;
    private final SecurityUtil securityUtil;

    public RentalRequestServiceImpl(RentalRequestRepository rentalRequestRepository,
                                    AssetRepository assetRepository,
                                    CustomerRepository customerRepository,
                                    ProviderRepository providerRepository,
                                    NotificationService notificationService,
                                    @Lazy RentalService rentalService,
                                    AssetServiceImpl assetServiceImpl,
                                    SecurityUtil securityUtil) {
        this.rentalRequestRepository = rentalRequestRepository;
        this.assetRepository = assetRepository;
        this.customerRepository = customerRepository;
        this.providerRepository = providerRepository;
        this.notificationService = notificationService;
        this.rentalService = rentalService;
        this.assetServiceImpl = assetServiceImpl;
        this.securityUtil = securityUtil;
    }

    @Override
    public RentalRequestResponse create(RentalRequestDto dto) {
        if (!dto.getEndDate().isAfter(dto.getStartDate()))
            throw new BadRequestException("End date must be after start date");

        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Asset asset = assetRepository.findById(dto.getAssetId())
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", dto.getAssetId()));

        if (!asset.isAvailable()) throw new BadRequestException("Asset is not available for rental");

        int days = (int) ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate());
        double totalAmount = days * asset.getPricePerDay();

        RentalRequest request = RentalRequest.builder()
            .customer(customer).asset(asset).provider(asset.getProvider())
            .startDate(dto.getStartDate()).endDate(dto.getEndDate())
            .rentalDays(days).totalAmount(totalAmount)
            .securityDeposit(asset.getSecurityDeposit())
            .customerNote(dto.getCustomerNote()).build();

        request = rentalRequestRepository.save(request);

        notificationService.sendNotification(
            asset.getProvider().getUser().getId(),
            "New Rental Request",
            customer.getUser().getFullName() + " has requested to rent your asset: " + asset.getName(),
            NotificationType.NEW_RENTAL_REQUEST);

        return toResponse(request);
    }

    @Override
    public RentalRequestResponse approve(Long id, String providerNote) {
        RentalRequest request = findAndAuthorizeProvider(id);
        if (request.getStatus() != RentalStatus.PENDING)
            throw new BadRequestException("Only pending requests can be approved");
        request.setStatus(RentalStatus.APPROVED);
        request.setProviderNote(providerNote);
        request = rentalRequestRepository.save(request);
        rentalService.createFromRequest(request);

        notificationService.sendNotification(
            request.getCustomer().getUser().getId(),
            "Rental Request Approved",
            "Your rental request for " + request.getAsset().getName() + " has been approved!",
            NotificationType.RENTAL_APPROVED);

        return toResponse(request);
    }

    @Override
    public RentalRequestResponse reject(Long id, String providerNote) {
        RentalRequest request = findAndAuthorizeProvider(id);
        if (request.getStatus() != RentalStatus.PENDING)
            throw new BadRequestException("Only pending requests can be rejected");
        request.setStatus(RentalStatus.REJECTED);
        request.setProviderNote(providerNote);
        request = rentalRequestRepository.save(request);

        notificationService.sendNotification(
            request.getCustomer().getUser().getId(),
            "Rental Request Rejected",
            "Your rental request for " + request.getAsset().getName() + " has been rejected.",
            NotificationType.RENTAL_REJECTED);

        return toResponse(request);
    }

    @Override
    public RentalRequestResponse cancel(Long id) {
        Long userId = securityUtil.getCurrentUserId();
        RentalRequest request = rentalRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("RentalRequest", "id", id));
        boolean isCustomer = request.getCustomer().getUser().getId().equals(userId);
        boolean isProvider = request.getProvider().getUser().getId().equals(userId);
        if (!isCustomer && !isProvider) throw new UnauthorizedException("Not authorized to cancel this request");
        if (request.getStatus() != RentalStatus.PENDING)
            throw new BadRequestException("Only pending requests can be cancelled");
        request.setStatus(RentalStatus.CANCELLED);
        return toResponse(rentalRequestRepository.save(request));
    }

    @Override
    @Transactional(readOnly = true)
    public RentalRequestResponse getById(Long id) {
        return toResponse(rentalRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("RentalRequest", "id", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RentalRequestResponse> getMyRequests(int page, int size) {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Page<RentalRequest> requestPage = rentalRequestRepository.findByCustomerId(
            customer.getId(), PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return toPageResponse(requestPage, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RentalRequestResponse> getProviderRequests(int page, int size, String status) {
        Long userId = securityUtil.getCurrentUserId();
        Provider provider = providerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found"));
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<RentalRequest> requestPage = (status != null && !status.isBlank())
            ? rentalRequestRepository.findByProviderIdAndStatus(provider.getId(), RentalStatus.valueOf(status.toUpperCase()), pageable)
            : rentalRequestRepository.findByProviderId(provider.getId(), pageable);
        return toPageResponse(requestPage, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RentalRequestResponse> getAllRequests(int page, int size) {
        Page<RentalRequest> requestPage = rentalRequestRepository.findAll(
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return toPageResponse(requestPage, page, size);
    }

    private RentalRequest findAndAuthorizeProvider(Long id) {
        Long userId = securityUtil.getCurrentUserId();
        RentalRequest request = rentalRequestRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("RentalRequest", "id", id));
        if (!request.getProvider().getUser().getId().equals(userId))
            throw new UnauthorizedException("Not authorized to manage this request");
        return request;
    }

    private PageResponse<RentalRequestResponse> toPageResponse(Page<RentalRequest> page, int pageNo, int size) {
        return PageResponse.<RentalRequestResponse>builder()
            .content(page.getContent().stream().map(this::toResponse).toList())
            .pageNo(pageNo).pageSize(size)
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .last(page.isLast()).build();
    }

    private RentalRequestResponse toResponse(RentalRequest r) {
        return RentalRequestResponse.builder()
            .id(r.getId())
            .customer(toCustomerResponse(r.getCustomer()))
            .asset(assetServiceImpl.toResponse(r.getAsset()))
            .provider(toProviderSummary(r.getProvider()))
            .startDate(r.getStartDate()).endDate(r.getEndDate())
            .rentalDays(r.getRentalDays()).totalAmount(r.getTotalAmount())
            .securityDeposit(r.getSecurityDeposit()).status(r.getStatus())
            .customerNote(r.getCustomerNote()).providerNote(r.getProviderNote())
            .createdAt(r.getCreatedAt()).build();
    }

    private CustomerResponse toCustomerResponse(Customer c) {
        return CustomerResponse.builder()
            .id(c.getId()).userId(c.getUser().getId())
            .fullName(c.getUser().getFullName()).email(c.getUser().getEmail())
            .phone(c.getUser().getPhone()).profilePicture(c.getUser().getProfilePicture())
            .address(c.getAddress()).city(c.getCity()).state(c.getState())
            .pincode(c.getPincode()).active(c.getUser().isActive())
            .createdAt(c.getCreatedAt()).build();
    }

    private ProviderSummaryResponse toProviderSummary(Provider p) {
        return ProviderSummaryResponse.builder()
            .id(p.getId()).userId(p.getUser().getId())
            .fullName(p.getUser().getFullName()).email(p.getUser().getEmail())
            .phone(p.getUser().getPhone()).profilePicture(p.getUser().getProfilePicture())
            .businessName(p.getBusinessName()).city(p.getCity()).state(p.getState())
            .subscriptionActive(p.isSubscriptionActive()).build();
    }
}
