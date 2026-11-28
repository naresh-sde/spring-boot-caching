# Spring Boot Caching

Caching made clean: **`@Cacheable`, `@CachePut`, `@CacheEvict` with Caffeine** — observe real latency differences.

## Concepts covered

| Concept | Where |
|---------|-------|
| `@EnableCaching` | `SpringBootCachingApplication` |
| `@Cacheable` (check-then-store) | `ProductService.getById` |
| `Cache#key` SpEL (`#id`, `#result.id()`) | all annotations |
| `@CachePut` (update cache with result) | `ProductService.save` |
| `@CacheEvict` single + `allEntries` | `delete`, `clearCache` |
| Caffeine manager: TTL 60s + max 100 + stats | `config/CacheConfig.java` |
| Cache hit vs miss (visible in logs + response time) | `ProductController.getById` |

## Run
```bash
mvn spring-boot:run
```

## See it working
```bash
# 1st call - CACHE MISS, ~150ms, log shows "read product ... from DB"
curl localhost:8080/api/products/1

# 2nd call - CACHE HIT, ~0ms, no DB log (same request returns instantly)
curl localhost:8080/api/products/1

# clear, then watch the next call miss again
curl -X POST localhost:8080/api/products/clear-cache
curl localhost:8080/api/products/1
```

Update flows keep the cache consistent:
```
DELETE /api/products/1          -> evicts that key
POST /api/products             -> @CachePut refreshes cached entry
```

## Production rules
1. **Cache key must be unique & stable** — `#id`, `#result.id()`, or composite keys.
2. Set **TTL + max size** — unbounded caches leak memory; stale data breaks correctness.
3. `@CachePut` on writes, `@CacheEvict` on deletes → no stale reads.
4. Annotate at the **service layer** so callers stay cache-unaware; public methods only (proxy limitation).
5. Monitor **hit rate** — Caffeine `recordStats()` + actuator integration.
6. Use **Redis** (`@Cacheable`) for shared, distributed caching across instances — same annotations, just a different cache provider.