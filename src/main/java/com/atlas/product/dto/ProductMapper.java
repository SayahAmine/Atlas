package com.atlas.product.dto;

import com.atlas.product.domain.Product;
import com.atlas.product.dto.ProductResponse;

public final class ProductMapper {

    private ProductMapper() {
        // utility class
    }

    public static ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }
        return new ProductResponse(
                product.getId(),
                product.getCreatedAt(),
                product.getUpdatedAt(),
                product.getSku(),
                product.getBareCode(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getSupplier(),
                product.getUnit(),
                product.getCostPrice(),
                product.getSellingPrice(),
                product.getQuantityInStock(),
                product.getMinimumStock(),
                product.getMaximumStock(),
                product.getActive()
        );
    }
}
