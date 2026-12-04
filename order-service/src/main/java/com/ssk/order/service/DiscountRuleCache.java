package com.ssk.order.service;

import com.ssk.cache.TtlLruCache;
import com.ssk.context.TenantContext;
import com.ssk.order.model.DiscountRule;
import com.ssk.order.repository.DiscountRuleRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * L1 in-JVM cache (striped-lock LRU + TTL) for active discount rules.
 * Rules are read on every order but change rarely — ideal cache candidate.
 * Writes invalidate the tenant's entry explicitly.
 */
@Component
public class DiscountRuleCache {

    private static final int MAX_ENTRIES = 500;
    private static final long TTL_SECONDS = 60;

    private final TtlLruCache<String, List<DiscountRule>> cache =
            new TtlLruCache<>(MAX_ENTRIES, TTL_SECONDS, TimeUnit.SECONDS);
    private final DiscountRuleRepository discountRuleRepository;

    public DiscountRuleCache(DiscountRuleRepository discountRuleRepository) {
        this.discountRuleRepository = discountRuleRepository;
    }

    public List<DiscountRule> activeRules(String tenantId) {
        List<DiscountRule> cached = cache.get(tenantId);
        if (cached != null) {
            return cached;
        }
        List<DiscountRule> rules = discountRuleRepository.findByTenantIdAndActiveTrue(tenantId);
        cache.put(tenantId, rules);
        return rules;
    }

    public void invalidate(String tenantId) {
        cache.invalidate(tenantId);
    }

    public void invalidateCurrentTenant() {
        cache.invalidate(TenantContext.getTenantId());
    }
}
