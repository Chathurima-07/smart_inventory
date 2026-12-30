package com.inventory.dto;

import com.inventory.entity.Product;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        Integer quantity,
        Integer minimumStockLevel,
        boolean lowStock,
        Instant createdAt,
        Instant updatedAt
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getQuantity(),
                product.getMinimumStockLevel(),
                product.getQuantity() < product.getMinimumStockLevel(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
