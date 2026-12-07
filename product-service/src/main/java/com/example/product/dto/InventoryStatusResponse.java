package com.example.product.dto;

public record InventoryStatusResponse(String sku, Integer quantity, boolean inStock) {
}
