package com.example.product.dto;

import java.math.BigDecimal;

public record ProductUpsertRequest(
    String sku,
    String name,
    String description,
    BigDecimal price
) {
}
