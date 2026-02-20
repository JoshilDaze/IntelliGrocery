package com.intelligrocery.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Tracks real-time stock levels for each product.
 * Maintains minimum and maximum thresholds to trigger restocking alerts.
 */
@Entity
@Table(name = "inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(name = "quantity_in_stock", nullable = false)
    @Builder.Default
    private Integer quantityInStock = 0;

    @Column(name = "minimum_stock_level", nullable = false)
    @Builder.Default
    private Integer minimumStockLevel = 10;

    @Column(name = "maximum_stock_level", nullable = false)
    @Builder.Default
    private Integer maximumStockLevel = 1000;

    @Column(name = "reorder_quantity")
    @Builder.Default
    private Integer reorderQuantity = 100;

    @Column(name = "warehouse_location", length = 100)
    private String warehouseLocation;

    /**
     * Checks whether the current stock is below the minimum threshold.
     */
    public boolean isLowStock() {
        return quantityInStock <= minimumStockLevel;
    }

    /**
     * Reduces stock by the given quantity. Throws if insufficient.
     */
    public void deductStock(int quantity) {
        if (this.quantityInStock < quantity) {
            throw new IllegalStateException(
                    "Insufficient stock for product ID " + product.getId() +
                    ". Available: " + quantityInStock + ", Requested: " + quantity);
        }
        this.quantityInStock -= quantity;
    }

    /**
     * Restores stock by the given quantity (used on order cancellation).
     */
    public void restoreStock(int quantity) {
        this.quantityInStock += quantity;
    }

    @Override
    public String toString() {
        return "Inventory{id=" + id + ", productId=" + product.getId() +
               ", qty=" + quantityInStock + "}";
    }
}
