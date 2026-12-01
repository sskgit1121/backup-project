package com.ssk.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Reusable thread-safe, tenant-isolated repository template for lightweight services.
 */
public class InMemoryTenantRepository<T> {

    private final Map<String, T> store = new ConcurrentHashMap<>();
    private final Function<T, String> idExtractor;
    private final Function<T, String> tenantExtractor;

    public InMemoryTenantRepository(Function<T, String> idExtractor, Function<T, String> tenantExtractor) {
        this.idExtractor = idExtractor;
        this.tenantExtractor = tenantExtractor;
    }

    public T save(T entity) {
        String id = idExtractor.apply(entity);
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Entity ID cannot be blank");
        }
        store.put(id, entity);
        return entity;
    }

    public Optional<T> findByIdAndTenantId(String id, String tenantId) {
        T entity = store.get(id);
        if (entity == null || !tenantId.equals(tenantExtractor.apply(entity))) {
            return Optional.empty();
        }
        return Optional.of(entity);
    }

    public List<T> findAllByTenantId(String tenantId) {
        return store.values().stream()
                .filter(entity -> tenantId.equals(tenantExtractor.apply(entity)))
                .toList();
    }

    public boolean deleteByIdAndTenantId(String id, String tenantId) {
        return findByIdAndTenantId(id, tenantId)
                .map(found -> store.remove(id, found))
                .orElse(false);
    }
}
