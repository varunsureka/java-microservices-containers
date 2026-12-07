package com.example.product.service;

import com.example.product.client.InventoryClient;
import com.example.product.dto.InventoryStatusResponse;
import com.example.product.dto.ProductResponse;
import com.example.product.dto.ProductUpsertRequest;
import com.example.product.entity.Product;
import com.example.product.repository.ProductRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryClient inventoryClient;

    public ProductService(ProductRepository productRepository, InventoryClient inventoryClient) {
        this.productRepository = productRepository;
        this.inventoryClient = inventoryClient;
    }

    public List<ProductResponse> getProductsWithStockStatus() {
        List<Product> products = productRepository.findAllByOrderByIdAsc();
        if (products.isEmpty()) {
            return List.of();
        }

        List<String> skus = products.stream().map(Product::getSku).toList();
        List<InventoryStatusResponse> inventoryStatuses = inventoryClient.getInventoryStatus(skus);

        Map<String, InventoryStatusResponse> inventoryBySku = inventoryStatuses.stream()
            .collect(Collectors.toMap(InventoryStatusResponse::sku, Function.identity()));

        return products.stream()
            .map(product -> toProductResponse(product, inventoryBySku))
            .toList();
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found for id: " + id));
        List<InventoryStatusResponse> inventoryStatuses = inventoryClient.getInventoryStatus(List.of(product.getSku()));
        Map<String, InventoryStatusResponse> inventoryBySku = inventoryStatuses.stream()
            .collect(Collectors.toMap(InventoryStatusResponse::sku, Function.identity()));
        return toProductResponse(product, inventoryBySku);
    }

    public ProductResponse createProduct(ProductUpsertRequest request) {
        validateRequest(request);
        productRepository.findBySku(request.sku()).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product SKU already exists: " + request.sku());
        });

        Product product = new Product();
        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());

        Product saved = productRepository.save(product);
        return getProductById(saved.getId());
    }

    public ProductResponse updateProduct(Long id, ProductUpsertRequest request) {
        validateRequest(request);
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found for id: " + id));

        if (productRepository.existsBySkuAndIdNot(request.sku(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product SKU already exists: " + request.sku());
        }

        product.setSku(request.sku());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());

        productRepository.save(product);
        return getProductById(id);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found for id: " + id);
        }
        productRepository.deleteById(id);
    }

    private ProductResponse toProductResponse(Product product, Map<String, InventoryStatusResponse> inventoryBySku) {
        InventoryStatusResponse inventory = inventoryBySku.get(product.getSku());
        Integer quantity = inventory == null ? 0 : inventory.quantity();
        boolean inStock = inventory != null && inventory.inStock();

        return new ProductResponse(
            product.getId(),
            product.getSku(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            quantity,
            inStock ? "IN_STOCK" : "OUT_OF_STOCK"
        );
    }

    private void validateRequest(ProductUpsertRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        if (isBlank(request.sku()) || isBlank(request.name()) || isBlank(request.description()) || request.price() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Fields sku, name, description and price are required"
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
