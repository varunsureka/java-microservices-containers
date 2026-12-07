package com.example.inventory.repository;

import com.example.inventory.entity.InventoryItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    List<InventoryItem> findBySkuIn(List<String> skus);

    Optional<InventoryItem> findBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);
}
