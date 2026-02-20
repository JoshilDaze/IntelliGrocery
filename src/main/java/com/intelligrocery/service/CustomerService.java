package com.intelligrocery.service;

import com.intelligrocery.dto.request.CustomerRequest;
import com.intelligrocery.dto.response.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Business contract for Customer management.
 */
public interface CustomerService {

    CustomerResponse registerCustomer(CustomerRequest request);

    CustomerResponse getCustomerById(Long id);

    CustomerResponse getCustomerByEmail(String email);

    Page<CustomerResponse> getAllActiveCustomers(Pageable pageable);

    Page<CustomerResponse> searchCustomers(String name, Pageable pageable);

    CustomerResponse updateCustomer(Long id, CustomerRequest request);

    void deactivateCustomer(Long id);

    void addLoyaltyPoints(Long customerId, int points);
}
