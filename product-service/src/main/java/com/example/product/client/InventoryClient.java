package com.example.product.client;

import com.example.product.dto.InventoryStatusResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @GetMapping("/api/inventory")
    List<InventoryStatusResponse> getInventoryStatus(@RequestParam("sku") List<String> skus);
}
