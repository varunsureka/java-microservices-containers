package com.example.inventory.dto;

public record InventoryStatusResponse(String sku, Integer quantity, boolean inStock) {
}
