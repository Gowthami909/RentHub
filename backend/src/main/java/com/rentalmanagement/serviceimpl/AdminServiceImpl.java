package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.constant.RentalStatus;
import com.rentalmanagement.dto.response.*;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.service.AdminService;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ProviderRepository providerRepository;
    private final CustomerRepository customerRepository;
    private final AssetRepository assetRepository;
    private final CategoryRepository categoryRepository;
    private final RentalRepository rentalRepository;
    private final RentalRequestRepository rentalRequestRepository;
    private final FeedbackRepository feedbackRepository;

    public AdminServiceImpl(UserRepository userRepository, ProviderRepository providerRepository,
                            CustomerRepository customerRepository, AssetRepository assetRepository,
                            CategoryRepository categoryRepository, RentalRepository rentalRepository,
                            RentalRequestRepository rentalRequestRepository,
                            FeedbackRepository feedbackRepository) {
        this.userRepository = userRepository;
        this.providerRepository = providerRepository;
        this.customerRepository = customerRepository;
        this.assetRepository = assetRepository;
        this.categoryRepository = categoryRepository;
        this.rentalRepository = rentalRepository;
        this.rentalRequestRepository = rentalRequestRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        int year = LocalDateTime.now().getYear();
        List<Object[]> monthlyData = rentalRepository.getMonthlyRevenue(year);
        Map<String, Double> monthlyRevenue = new LinkedHashMap<>();
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        for (Object[] row : monthlyData) {
            int month = ((Number) row[0]).intValue();
            double revenue = ((Number) row[1]).doubleValue();
            monthlyRevenue.put(months[month - 1], revenue);
        }
        Double totalRevenue = rentalRepository.getTotalRevenue();
        Double platformRevenue = rentalRepository.getTotalPlatformRevenue();

        return AdminDashboardResponse.builder()
            .totalProviders(providerRepository.count())
            .totalCustomers(customerRepository.count())
            .totalAssets(assetRepository.count())
            .totalCategories(categoryRepository.count())
            .totalRentals(rentalRepository.count())
            .activeRentals(rentalRepository.countByStatus(RentalStatus.ACTIVE))
            .completedRentals(rentalRepository.countByStatus(RentalStatus.COMPLETED))
            .pendingRequests(rentalRequestRepository.countByStatus(RentalStatus.PENDING))
            .totalRevenue(totalRevenue != null ? totalRevenue : 0.0)
            .platformRevenue(platformRevenue != null ? platformRevenue : 0.0)
            .activeSubscriptions(providerRepository.countActiveSubscriptions())
            .monthlyRevenue(monthlyRevenue).build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProviderResponse> getAllProviders(int page, int size) {
        Page<Provider> providerPage = providerRepository.findAll(
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return PageResponse.<ProviderResponse>builder()
            .content(providerPage.getContent().stream().map(this::toProviderResponse).toList())
            .pageNo(page).pageSize(size)
            .totalElements(providerPage.getTotalElements())
            .totalPages(providerPage.getTotalPages())
            .last(providerPage.isLast()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getAllCustomers(int page, int size) {
        Page<Customer> customerPage = customerRepository.findAll(
            PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return PageResponse.<CustomerResponse>builder()
            .content(customerPage.getContent().stream().map(this::toCustomerResponse).toList())
            .pageNo(page).pageSize(size)
            .totalElements(customerPage.getTotalElements())
            .totalPages(customerPage.getTotalPages())
            .last(customerPage.isLast()).build();
    }

    @Override
    public void suspendUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    public void activateUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setActive(true);
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public ProviderResponse getProviderById(Long id) {
        return toProviderResponse(providerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Provider", "id", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        return toCustomerResponse(customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id)));
    }

    private ProviderResponse toProviderResponse(Provider p) {
        Double avgRating = feedbackRepository.getAverageRatingByProviderId(p.getId());
        return ProviderResponse.builder()
            .id(p.getId()).userId(p.getUser().getId())
            .fullName(p.getUser().getFullName()).email(p.getUser().getEmail())
            .phone(p.getUser().getPhone()).profilePicture(p.getUser().getProfilePicture())
            .businessName(p.getBusinessName()).businessDescription(p.getBusinessDescription())
            .businessAddress(p.getBusinessAddress()).city(p.getCity()).state(p.getState())
            .pincode(p.getPincode()).subscriptionActive(p.isSubscriptionActive())
            .subscriptionExpiry(p.getSubscriptionExpiry()).totalEarnings(p.getTotalEarnings())
            .totalAssets(assetRepository.countByProviderId(p.getId()))
            .averageRating(avgRating != null ? avgRating : 0.0)
            .createdAt(p.getCreatedAt()).build();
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
}
