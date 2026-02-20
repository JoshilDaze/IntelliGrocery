package com.intelligrocery.service.impl;

import com.intelligrocery.dto.request.CustomerRequest;
import com.intelligrocery.dto.response.CustomerResponse;
import com.intelligrocery.entity.Customer;
import com.intelligrocery.exception.DuplicateResourceException;
import com.intelligrocery.exception.ResourceNotFoundException;
import com.intelligrocery.repository.CustomerRepository;
import com.intelligrocery.repository.OrderRepository;
import com.intelligrocery.service.CustomerService;
import com.intelligrocery.util.EntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Concrete implementation of {@link CustomerService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    @CacheEvict(value = "customers", allEntries = true)
    public CustomerResponse registerCustomer(CustomerRequest request) {
        log.info("Registering customer with email: {}", request.getEmail());

        if (customerRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("Customer", "email", request.getEmail());
        }

        Customer customer = Customer.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail().toLowerCase())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .pincode(request.getPincode())
                .build();

        Customer saved = customerRepository.save(customer);
        log.info("Customer registered with ID: {}", saved.getId());
        return EntityMapper.toCustomerResponse(saved, 0);
    }

    @Override
    @Cacheable(value = "customers", key = "#id")
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findOrThrow(id);
        long orderCount = orderRepository.countOrdersByCustomer(id);
        return EntityMapper.toCustomerResponse(customer, orderCount);
    }

    @Override
    @Cacheable(value = "customers", key = "'email:' + #email")
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
        long orderCount = orderRepository.countOrdersByCustomer(customer.getId());
        return EntityMapper.toCustomerResponse(customer, orderCount);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllActiveCustomers(Pageable pageable) {
        return customerRepository.findByActiveTrue(pageable)
                .map(c -> EntityMapper.toCustomerResponse(c,
                        orderRepository.countOrdersByCustomer(c.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> searchCustomers(String name, Pageable pageable) {
        return customerRepository.searchByName(name, pageable)
                .map(c -> EntityMapper.toCustomerResponse(c,
                        orderRepository.countOrdersByCustomer(c.getId())));
    }

    @Override
    @Transactional
    @CacheEvict(value = "customers", allEntries = true)
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = findOrThrow(id);

        if (!customer.getEmail().equalsIgnoreCase(request.getEmail()) &&
                customerRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("Customer", "email", request.getEmail());
        }

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail().toLowerCase());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setPincode(request.getPincode());

        long orderCount = orderRepository.countOrdersByCustomer(id);
        return EntityMapper.toCustomerResponse(customerRepository.save(customer), orderCount);
    }

    @Override
    @Transactional
    @CacheEvict(value = "customers", allEntries = true)
    public void deactivateCustomer(Long id) {
        Customer customer = findOrThrow(id);
        customer.setActive(false);
        customerRepository.save(customer);
        log.info("Customer ID {} deactivated", id);
    }

    @Override
    @Transactional
    public void addLoyaltyPoints(Long customerId, int points) {
        Customer customer = findOrThrow(customerId);
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + points);
        customerRepository.save(customer);
        log.debug("Added {} loyalty points to customer ID {}", points, customerId);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Customer findOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }
}
