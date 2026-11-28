package com.naresh.caching.service;

import com.naresh.caching.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public ProductService() {
        store.put(1L, new Product(1L, "Laptop", 79999));
        store.put(2L, new Product(2L, "Mouse", 499));
    }

    // @Cacheable returns the cached value when present, otherwise runs the method and stores the result.
    @Cacheable(cacheNames = "products", key = "#id")
    public Product getById(Long id) {
        // simulate expensive DB read
        simulateDbDelay(150);
        log.info(">>> [CACHE MISS] read product {} from DB", id);
        return store.get(id);
    }

    // @CachePut always runs the method and then refreshes the cache entry.
    @CachePut(cacheNames = "products", key = "#result.id()")
    public Product save(Product product) {
        log.info(">>> DB write for product {}", product.id());
        store.put(product.id(), product);
        return product;
    }

    // @CacheEvict drops the entry once the method runs successfully.
    @CacheEvict(cacheNames = "products", key = "#id")
    public void delete(Long id) {
        log.info(">>> DB delete for product {}", id);
        store.remove(id);
    }

    @CacheEvict(cacheNames = "products", allEntries = true)
    public void clearCache() {
        log.info(">>> Cleared all product cache entries");
    }

    private void simulateDbDelay(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}