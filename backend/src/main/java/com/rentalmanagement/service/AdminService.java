package com.rentalmanagement.service;

import com.rentalmanagement.dto.response.*;

public interface AdminService {
    AdminDashboardResponse getDashboard();
    PageResponse<ProviderResponse> getAllProviders(int page, int size);
    PageResponse<CustomerResponse> getAllCustomers(int page, int size);
    void suspendUser(Long userId);
    void activateUser(Long userId);
    ProviderResponse getProviderById(Long id);
    CustomerResponse getCustomerById(Long id);
}
