package com.intelligrocery.repository;

import com.intelligrocery.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Data access layer for Inventory entities.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(Long productId);

    @Query("SELECT i FROM Inventory i WHERE i.quantityInStock <= i.minimumStockLevel")
    List<Inventory> findAllLowStock();

    @Query("SELECT i FROM Inventory i WHERE i.quantityInStock = 0")
    List<Inventory> findAllOutOfStock();

    @Modifying
    @Query("UPDATE Inventory i SET i.quantityInStock = i.quantityInStock + :qty WHERE i.product.id = :productId")
    int restockProduct(@Param("productId") Long productId, @Param("qty") int qty);
}
