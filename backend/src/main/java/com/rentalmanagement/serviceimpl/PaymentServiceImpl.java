package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.constant.AppConstants;
import com.rentalmanagement.constant.NotificationType;
import com.rentalmanagement.constant.PaymentStatus;
import com.rentalmanagement.dto.request.PaymentRequest;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.dto.response.PaymentResponse;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.service.NotificationService;
import com.rentalmanagement.service.PaymentService;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PlatformFeeRepository platformFeeRepository;
    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final ProviderRepository providerRepository;
    private final NotificationService notificationService;
    private final SecurityUtil securityUtil;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              PlatformFeeRepository platformFeeRepository,
                              RentalRepository rentalRepository,
                              CustomerRepository customerRepository,
                              ProviderRepository providerRepository,
                              NotificationService notificationService,
                              SecurityUtil securityUtil) {
        this.paymentRepository = paymentRepository;
        this.platformFeeRepository = platformFeeRepository;
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.providerRepository = providerRepository;
        this.notificationService = notificationService;
        this.securityUtil = securityUtil;
    }

    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Rental rental = rentalRepository.findById(request.getRentalId())
            .orElseThrow(() -> new ResourceNotFoundException("Rental", "id", request.getRentalId()));

        if (paymentRepository.findByRentalId(rental.getId()).isPresent())
            throw new BadRequestException("Payment already processed for this rental");

        Payment payment = Payment.builder()
            .rental(rental).customer(customer)
            .transactionId(UUID.randomUUID().toString())
            .rentalAmount(rental.getRentalAmount())
            .securityDeposit(rental.getSecurityDeposit())
            .platformFee(rental.getPlatformFee())
            .totalAmount(rental.getTotalAmount())
            .status(PaymentStatus.COMPLETED)
            .paymentMethod(request.getPaymentMethod()).build();

        payment = paymentRepository.save(payment);

        notificationService.sendNotification(
            rental.getProvider().getUser().getId(),
            "Payment Received",
            "Payment of ₹" + rental.getRentalAmount() + " received for " + rental.getAsset().getName(),
            NotificationType.PAYMENT_RECEIVED);

        return toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getByRentalId(Long rentalId) {
        Payment payment = paymentRepository.findByRentalId(rentalId)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found for rental: " + rentalId));
        return toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> getMyPayments(int page, int size) {
        Long userId = securityUtil.getCurrentUserId();
        Customer customer = customerRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        Page<Payment> paymentPage = paymentRepository.findByCustomerId(
            customer.getId(), PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return PageResponse.<PaymentResponse>builder()
            .content(paymentPage.getContent().stream().map(this::toResponse).toList())
            .pageNo(page).pageSize(size)
            .totalElements(paymentPage.getTotalElements())
            .totalPages(paymentPage.getTotalPages())
            .last(paymentPage.isLast()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> getAllPayments(int page, int size) {
        Page<Payment> paymentPage = paymentRepository.findAll(
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return PageResponse.<PaymentResponse>builder()
            .content(paymentPage.getContent().stream().map(this::toResponse).toList())
            .pageNo(page).pageSize(size)
            .totalElements(paymentPage.getTotalElements())
            .totalPages(paymentPage.getTotalPages())
            .last(paymentPage.isLast()).build();
    }

    @Override
    public PaymentResponse payPlatformFee(Long providerId, String billingMonth) {
        Provider provider = providerRepository.findById(providerId)
            .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", providerId));

        platformFeeRepository.findByProviderIdAndBillingMonth(providerId, billingMonth)
            .filter(f -> f.getStatus() == PaymentStatus.COMPLETED)
            .ifPresent(f -> { throw new BadRequestException("Platform fee already paid for " + billingMonth); });

        PlatformFee fee = platformFeeRepository.findByProviderIdAndBillingMonth(providerId, billingMonth)
            .orElse(PlatformFee.builder().provider(provider)
                .amount(AppConstants.MONTHLY_PLATFORM_FEE).billingMonth(billingMonth).build());

        fee.setStatus(PaymentStatus.COMPLETED);
        fee.setTransactionId(UUID.randomUUID().toString());
        fee.setPaidAt(LocalDateTime.now());
        platformFeeRepository.save(fee);

        provider.setSubscriptionActive(true);
        providerRepository.save(provider);

        notificationService.notifyAdmins("Platform Fee Received",
            provider.getUser().getFullName() + " paid platform fee for " + billingMonth);

        return PaymentResponse.builder()
            .id(fee.getId()).transactionId(fee.getTransactionId())
            .totalAmount(fee.getAmount()).status(fee.getStatus())
            .createdAt(fee.getCreatedAt()).build();
    }

    private PaymentResponse toResponse(Payment p) {
        return PaymentResponse.builder()
            .id(p.getId()).rentalId(p.getRental().getId())
            .transactionId(p.getTransactionId())
            .rentalAmount(p.getRentalAmount()).securityDeposit(p.getSecurityDeposit())
            .platformFee(p.getPlatformFee()).totalAmount(p.getTotalAmount())
            .status(p.getStatus()).paymentMethod(p.getPaymentMethod())
            .createdAt(p.getCreatedAt()).build();
    }
}
