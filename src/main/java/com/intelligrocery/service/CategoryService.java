package com.intelligrocery.service;

import com.intelligrocery.dto.request.CategoryRequest;
import com.intelligrocery.dto.response.CategoryResponse;

import java.util.List;

/**
 * Business contract for Category management.
 */
public interface CategoryService {

    CategoryResponse createCategory(CategoryRequest request);

    CategoryResponse getCategoryById(Long id);

    List<CategoryResponse> getAllCategories();

    List<CategoryResponse> getActiveCategories();

    CategoryResponse updateCategory(Long id, CategoryRequest request);

    void deleteCategory(Long id);
}
