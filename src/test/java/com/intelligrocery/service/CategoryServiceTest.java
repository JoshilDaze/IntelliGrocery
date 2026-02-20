package com.intelligrocery.service;

import com.intelligrocery.dto.request.CategoryRequest;
import com.intelligrocery.dto.response.CategoryResponse;
import com.intelligrocery.entity.Category;
import com.intelligrocery.exception.DuplicateResourceException;
import com.intelligrocery.exception.ResourceNotFoundException;
import com.intelligrocery.repository.CategoryRepository;
import com.intelligrocery.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryService Unit Tests")
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private CategoryRequest validRequest;
    private Category savedCategory;

    @BeforeEach
    void setUp() {
        validRequest = new CategoryRequest();
        validRequest.setName("Dairy");
        validRequest.setDescription("Milk, cheese, butter and more");
        validRequest.setActive(true);

        savedCategory = Category.builder()
                .id(1L)
                .name("Dairy")
                .description("Milk, cheese, butter and more")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Should create category when name is unique")
    void createCategory_WhenNameIsUnique_ShouldSucceed() {
        when(categoryRepository.existsByNameIgnoreCase("Dairy")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        CategoryResponse response = categoryService.createCategory(validRequest);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Dairy");
        assertThat(response.isActive()).isTrue();

        verify(categoryRepository).existsByNameIgnoreCase("Dairy");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when category name already exists")
    void createCategory_WhenNameExists_ShouldThrowDuplicate() {
        when(categoryRepository.existsByNameIgnoreCase("Dairy")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(validRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Dairy");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should return category by ID when it exists")
    void getCategoryById_WhenExists_ShouldReturnResponse() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(savedCategory));

        CategoryResponse response = categoryService.getCategoryById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Dairy");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when category not found")
    void getCategoryById_WhenNotFound_ShouldThrowNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Category")
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should soft-delete category by setting active=false")
    void deleteCategory_ShouldSetActiveFalse() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(savedCategory));
        when(categoryRepository.save(any())).thenReturn(savedCategory);

        categoryService.deleteCategory(1L);

        assertThat(savedCategory.isActive()).isFalse();
        verify(categoryRepository).save(savedCategory);
    }
}
