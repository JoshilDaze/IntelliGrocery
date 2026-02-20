package com.intelligrocery.service;

import com.intelligrocery.dto.request.ProductRequest;
import com.intelligrocery.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business contract for Product management.
 */
public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse getProductById(Long id);

    ProductResponse getProductBySku(String sku);

    Page<ProductResponse> getAllActiveProducts(Pageable pageable);

    Page<ProductResponse> searchProducts(String keyword, Pageable pageable);

    List<ProductResponse> getProductsByCategory(Long categoryId);

    List<ProductResponse> getProductsByPriceRange(BigDecimal min, BigDecimal max);

    List<ProductResponse> getLowStockProducts();

    ProductResponse updateProduct(Long id, ProductRequest request);

    void deactivateProduct(Long id);
}
