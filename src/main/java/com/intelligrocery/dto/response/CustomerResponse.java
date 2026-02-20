package com.intelligrocery.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Outbound representation of a Customer.
 */
@Data
@Builder
public class CustomerResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String pincode;
    private Integer loyaltyPoints;
    private boolean active;
    private long totalOrders;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
