package com.naresh.caching.controller;

import com.naresh.caching.model.Product;
import com.naresh.caching.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Call twice - second call returns INSTANTLY from cache
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        long start = System.nanoTime();
        Product p = productService.getById(id);
        long ms = (System.nanoTime() - start) / 1_000_000;
        return Map.of(
                "product", p,
                "responseTimeMs", ms
        );
    }

    @PostMapping
    public Product save(@RequestBody Product product) {
        return productService.save(product);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        productService.delete(id);
        return Map.of("status", "deleted + cache evicted");
    }

    @PostMapping("/clear-cache")
    public Map<String, String> clear() {
        productService.clearCache();
        return Map.of("status", "cache cleared");
    }
}