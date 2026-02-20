package com.intelligrocery.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Outbound representation of a Category.
 */
@Data
@Builder
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
    private boolean active;
    private int productCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
