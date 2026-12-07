package com.example.product.repository;

import com.example.product.entity.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findAllByOrderByIdAsc();

    Optional<Product> findBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);
}
