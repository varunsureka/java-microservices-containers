package com.example.inventory.service;

import com.example.inventory.dto.InventoryStatusResponse;
import com.example.inventory.dto.InventoryUpsertRequest;
import com.example.inventory.entity.InventoryItem;
import com.example.inventory.repository.InventoryItemRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;

    public InventoryService(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    public List<InventoryStatusResponse> getInventoryStatus(List<String> skus) {
        List<InventoryItem> inventoryItems = inventoryItemRepository.findBySkuIn(skus);
        Map<String, InventoryItem> itemsBySku = inventoryItems.stream()
            .collect(Collectors.toMap(InventoryItem::getSku, Function.identity()));

        return skus.stream()
            .map(sku -> {
                InventoryItem item = itemsBySku.get(sku);
                if (item == null) {
                    return new InventoryStatusResponse(sku, 0, false);
                }
                boolean inStock = item.getQuantity() != null && item.getQuantity() > 0;
                return new InventoryStatusResponse(item.getSku(), item.getQuantity(), inStock);
            })
            .toList();
    }

    public List<InventoryStatusResponse> getAllInventoryItems() {
        return inventoryItemRepository.findAll().stream()
            .map(this::toStatusResponse)
            .toList();
    }

    public InventoryStatusResponse getInventoryById(Long id) {
        InventoryItem item = inventoryItemRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory item not found for id: " + id));
        return toStatusResponse(item);
    }

    public InventoryStatusResponse createInventoryItem(InventoryUpsertRequest request) {
        validateRequest(request);
        inventoryItemRepository.findBySku(request.sku()).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inventory SKU already exists: " + request.sku());
        });

        InventoryItem item = new InventoryItem();
        item.setSku(request.sku());
        item.setQuantity(request.quantity());
        InventoryItem saved = inventoryItemRepository.save(item);
        return toStatusResponse(saved);
    }

    public InventoryStatusResponse updateInventoryItem(Long id, InventoryUpsertRequest request) {
        validateRequest(request);
        InventoryItem item = inventoryItemRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory item not found for id: " + id));

        if (inventoryItemRepository.existsBySkuAndIdNot(request.sku(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inventory SKU already exists: " + request.sku());
        }

        item.setSku(request.sku());
        item.setQuantity(request.quantity());
        InventoryItem saved = inventoryItemRepository.save(item);
        return toStatusResponse(saved);
    }

    public void deleteInventoryItem(Long id) {
        if (!inventoryItemRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory item not found for id: " + id);
        }
        inventoryItemRepository.deleteById(id);
    }

    private InventoryStatusResponse toStatusResponse(InventoryItem item) {
        boolean inStock = item.getQuantity() != null && item.getQuantity() > 0;
        return new InventoryStatusResponse(item.getSku(), item.getQuantity(), inStock);
    }

    private void validateRequest(InventoryUpsertRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        if (isBlank(request.sku()) || request.quantity() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Fields sku and quantity are required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
