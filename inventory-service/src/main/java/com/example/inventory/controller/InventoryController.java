package com.example.inventory.controller;

import com.example.inventory.dto.InventoryStatusResponse;
import com.example.inventory.dto.InventoryUpsertRequest;
import com.example.inventory.service.InventoryService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/api/inventory")
    public List<InventoryStatusResponse> getInventoryStatus(@RequestParam("sku") List<String> skus) {
        return inventoryService.getInventoryStatus(skus);
    }

    @GetMapping("/api/inventory/items")
    public List<InventoryStatusResponse> getAllInventoryItems() {
        return inventoryService.getAllInventoryItems();
    }

    @GetMapping("/api/inventory/{id}")
    public InventoryStatusResponse getInventoryById(@PathVariable("id") Long id) {
        return inventoryService.getInventoryById(id);
    }

    @PostMapping("/api/inventory")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryStatusResponse createInventoryItem(@RequestBody InventoryUpsertRequest request) {
        return inventoryService.createInventoryItem(request);
    }

    @PutMapping("/api/inventory/{id}")
    public InventoryStatusResponse updateInventoryItem(
        @PathVariable("id") Long id,
        @RequestBody InventoryUpsertRequest request
    ) {
        return inventoryService.updateInventoryItem(id, request);
    }

    @DeleteMapping("/api/inventory/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInventoryItem(@PathVariable("id") Long id) {
        inventoryService.deleteInventoryItem(id);
    }
}
