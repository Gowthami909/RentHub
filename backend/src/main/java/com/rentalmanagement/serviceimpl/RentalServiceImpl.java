package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.constant.AppConstants;
import com.rentalmanagement.constant.NotificationType;
import com.rentalmanagement.constant.RentalStatus;
import com.rentalmanagement.dto.response.*;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.exception.UnauthorizedException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.service.NotificationService;
import com.rentalmanagement.service.RentalService;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;
    private final ProviderRepository providerRepository;
    private final CustomerRepository customerRepository;
    private final NotificationService notificationService;
    private final AssetServiceImpl assetServiceImpl;
    private final SecurityUtil securityUtil;

    public RentalServiceImpl(RentalRepository rentalRepository,
                             ProviderRepository providerRepository,
                             CustomerRepository customerRepository,
                             NotificationService notificationService,
                             AssetServiceImpl assetServiceImpl,
                             SecurityUtil securityUtil) {
        this.rentalRepository = rentalRepository;
        this.providerRepository = providerRepository;
        this.customerRepository = customerRepository;
        this.notificationService = notificationService;
        this.assetServiceImpl = assetServiceImpl;
        this.securityUtil = securityUtil;
    }

    @Override
    public RentalResponse createFromRequest(RentalRequest req) {
        double platformFee = req.getTotalAmount() * AppConstants.PLATFORM_FEE_PERCENTAGE / 100;
        Rental rental = Rental.builder()
            .rentalRequest(req).customer(req.getCustomer()).asset(req.getAsset())
            .provider(req.getProvider()).startDate(req.getStartDate()).endDate(req.getEndDate())
            .dueDate(req.getEndDate()).rentalDays(req.getRentalDays())
            .rentalAmount(req.getTotalAmount()).securityDeposit(req.getSecurityDeposit())
            .platformFee(platformFee).totalAmount(req.getTotalAmount() + req.getSecurityDeposit())
            .status(RentalStatus.ACTIVE).build();
        return toResponse(rentalRepository.save(rental));
    }

    @Override
    @Transactional(readOnly = true)
    public RentalResponse getById(Long id) {
        return toResponse(rentalRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rental", "id", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RentalResponse> getMyRentals(int page, int size, String status) {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Rental> rentalPage = (status != null && !status.isBlank())
            ? rentalRepository.findByCustomerIdAndStatus(customer.getId(), RentalStatus.valueOf(status.toUpperCase()), pageable)
            : rentalRepository.findByCustomerId(customer.getId(), pageable);
        return toPageResponse(rentalPage, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RentalResponse> getProviderRentals(int page, int size, String status) {
        Long userId = securityUtil.getCurrentUserId();
        Provider provider = providerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Provider profile not found"));
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Rental> rentalPage = (status != null && !status.isBlank())
            ? rentalRepository.findByProviderIdAndStatus(provider.getId(), RentalStatus.valueOf(status.toUpperCase()), pageable)
            : rentalRepository.findByProviderId(provider.getId(), pageable);
        return toPageResponse(rentalPage, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RentalResponse> getAllRentals(int page, int size) {
        Page<Rental> rentalPage = rentalRepository.findAll(
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return toPageResponse(rentalPage, page, size);
    }

    @Override
    public RentalResponse returnAsset(Long id, String returnNote) {
        Long userId = securityUtil.getCurrentUserId();
        Rental rental = rentalRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rental", "id", id));
        if (!rental.getCustomer().getUser().getId().equals(userId))
            throw new UnauthorizedException("Not authorized to return this rental");
        if (rental.getStatus() != RentalStatus.ACTIVE)
            throw new BadRequestException("Only active rentals can be returned");
        rental.setStatus(RentalStatus.RETURNED);
        rental.setReturnedAt(LocalDateTime.now());
        rental.setReturnNote(returnNote);
        rental = rentalRepository.save(rental);

        notificationService.sendNotification(
            rental.getProvider().getUser().getId(),
            "Asset Return Initiated",
            rental.getCustomer().getUser().getFullName() + " has returned: " + rental.getAsset().getName(),
            NotificationType.RETURN_CONFIRMED);

        return toResponse(rental);
    }

    @Override
    public RentalResponse confirmReturn(Long id) {
        Long userId = securityUtil.getCurrentUserId();
        Rental rental = rentalRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rental", "id", id));
        if (!rental.getProvider().getUser().getId().equals(userId))
            throw new UnauthorizedException("Not authorized to confirm this return");
        if (rental.getStatus() != RentalStatus.RETURNED)
            throw new BadRequestException("Asset must be in RETURNED state to confirm");
        rental.setStatus(RentalStatus.COMPLETED);

        Provider provider = rental.getProvider();
        provider.setTotalEarnings(provider.getTotalEarnings() + rental.getRentalAmount());
        providerRepository.save(provider);

        notificationService.sendNotification(
            rental.getCustomer().getUser().getId(),
            "Return Confirmed",
            "Your return of " + rental.getAsset().getName() + " has been confirmed. Rental completed!",
            NotificationType.RETURN_CONFIRMED);

        return toResponse(rentalRepository.save(rental));
    }

    private PageResponse<RentalResponse> toPageResponse(Page<Rental> page, int pageNo, int size) {
        return PageResponse.<RentalResponse>builder()
            .content(page.getContent().stream().map(this::toResponse).toList())
            .pageNo(pageNo).pageSize(size)
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .last(page.isLast()).build();
    }

    RentalResponse toResponse(Rental r) {
        CustomerResponse customerResponse = CustomerResponse.builder()
            .id(r.getCustomer().getId()).userId(r.getCustomer().getUser().getId())
            .fullName(r.getCustomer().getUser().getFullName()).email(r.getCustomer().getUser().getEmail())
            .phone(r.getCustomer().getUser().getPhone())
            .profilePicture(r.getCustomer().getUser().getProfilePicture())
            .city(r.getCustomer().getCity()).state(r.getCustomer().getState()).build();

        ProviderSummaryResponse providerSummary = ProviderSummaryResponse.builder()
            .id(r.getProvider().getId()).userId(r.getProvider().getUser().getId())
            .fullName(r.getProvider().getUser().getFullName()).email(r.getProvider().getUser().getEmail())
            .phone(r.getProvider().getUser().getPhone())
            .profilePicture(r.getProvider().getUser().getProfilePicture())
            .businessName(r.getProvider().getBusinessName())
            .city(r.getProvider().getCity()).state(r.getProvider().getState())
            .subscriptionActive(r.getProvider().isSubscriptionActive()).build();

        return RentalResponse.builder()
            .id(r.getId()).customer(customerResponse)
            .asset(assetServiceImpl.toResponse(r.getAsset()))
            .provider(providerSummary)
            .startDate(r.getStartDate()).endDate(r.getEndDate()).dueDate(r.getDueDate())
            .rentalDays(r.getRentalDays()).rentalAmount(r.getRentalAmount())
            .securityDeposit(r.getSecurityDeposit()).platformFee(r.getPlatformFee())
            .totalAmount(r.getTotalAmount()).status(r.getStatus())
            .returnedAt(r.getReturnedAt()).returnNote(r.getReturnNote())
            .createdAt(r.getCreatedAt()).build();
    }
}
