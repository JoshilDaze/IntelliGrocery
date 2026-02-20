package com.intelligrocery.service.impl;

import com.intelligrocery.dto.request.ProductRequest;
import com.intelligrocery.dto.response.ProductResponse;
import com.intelligrocery.entity.Category;
import com.intelligrocery.entity.Inventory;
import com.intelligrocery.entity.Product;
import com.intelligrocery.exception.DuplicateResourceException;
import com.intelligrocery.exception.ResourceNotFoundException;
import com.intelligrocery.repository.CategoryRepository;
import com.intelligrocery.repository.InventoryRepository;
import com.intelligrocery.repository.ProductRepository;
import com.intelligrocery.service.ProductService;
import com.intelligrocery.util.EntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Concrete implementation of {@link ProductService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Creating product with SKU: {}", request.getSku());

        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "SKU", request.getSku());
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Product product = Product.builder()
                .name(request.getName())
                .sku(request.getSku().toUpperCase())
                .description(request.getDescription())
                .price(request.getPrice())
                .unit(request.getUnit())
                .brand(request.getBrand())
                .active(request.isActive())
                .category(category)
                .build();

        Product savedProduct = productRepository.save(product);

        // Auto-create inventory record for the new product
        Inventory inventory = Inventory.builder()
                .product(savedProduct)
                .quantityInStock(request.getInitialStock())
                .minimumStockLevel(request.getMinimumStockLevel())
                .maximumStockLevel(request.getMaximumStockLevel())
                .warehouseLocation(request.getWarehouseLocation())
                .build();

        inventoryRepository.save(inventory);
        savedProduct.setInventory(inventory);

        log.info("Product created with ID: {}", savedProduct.getId());
        return EntityMapper.toProductResponse(savedProduct);
    }

    @Override
    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = findOrThrow(id);
        return EntityMapper.toProductResponse(product);
    }

    @Override
    @Cacheable(value = "products", key = "'sku:' + #sku")
    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "SKU", sku));
        return EntityMapper.toProductResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllActiveProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable)
                .map(EntityMapper::toProductResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        log.debug("Searching products with keyword: {}", keyword);
        return productRepository.searchByKeyword(keyword, pageable)
                .map(EntityMapper::toProductResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryIdAndActiveTrue(categoryId).stream()
                .map(EntityMapper::toProductResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByPriceRange(BigDecimal min, BigDecimal max) {
        return productRepository.findByPriceRange(min, max).stream()
                .map(EntityMapper::toProductResponse)
                .toList();
    }

    @Override
    @Cacheable(value = "products", key = "'low-stock'")
    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts() {
        return productRepository.findLowStockProducts().stream()
                .map(EntityMapper::toProductResponse)
                .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        log.info("Updating product ID: {}", id);
        Product product = findOrThrow(id);

        // SKU uniqueness check if changed
        if (!product.getSku().equalsIgnoreCase(request.getSku()) &&
                productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "SKU", request.getSku());
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        product.setName(request.getName());
        product.setSku(request.getSku().toUpperCase());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setUnit(request.getUnit());
        product.setBrand(request.getBrand());
        product.setActive(request.isActive());
        product.setCategory(category);

        return EntityMapper.toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void deactivateProduct(Long id) {
        Product product = findOrThrow(id);
        product.setActive(false);
        productRepository.save(product);
        log.info("Product ID {} deactivated", id);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Product findOrThrow(Long id) {
        return productRepository.findByIdWithInventory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }
}
