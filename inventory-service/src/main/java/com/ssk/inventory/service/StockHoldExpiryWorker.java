package com.ssk.inventory.service;

import com.ssk.inventory.model.StockHold;
import com.ssk.inventory.repository.StockHoldRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;

/**
 * Per-hold expiry in its own transaction — separate bean so the
 * {@code @Transactional} proxy actually applies when invoked by
 * {@link HoldExpiryService#expireDueHolds()}.
 */
@Service
public class StockHoldExpiryWorker {

    private final StockHoldRepository stockHoldRepository;
    private final HoldExpirySupport support;

    public StockHoldExpiryWorker(StockHoldRepository stockHoldRepository,
                                 HoldExpirySupport support) {
        this.stockHoldRepository = stockHoldRepository;
        this.support = support;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean expireOne(Long holdId, String tenantId) {
        com.ssk.context.TenantContext.setTenantId(tenantId);
        // The tenant must stay bound until the transaction commits — entity
        // @PreUpdate guards read TenantContext during flush, which happens
        // after this method returns. Clear only after completion.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                com.ssk.context.TenantContext.clear();
            }
        });
        try {
            StockHold hold = stockHoldRepository
                    .findByIdAndTenantId(holdId, tenantId)
                    .orElse(null);
            if (hold == null || hold.getStatus() != StockHold.Status.HELD
                    || hold.getExpiresAt().isAfter(Instant.now())) {
                return false;
            }
            support.releaseHeldQuantity(hold);
            hold.setStatus(StockHold.Status.EXPIRED);
            stockHoldRepository.save(hold);
            return true;
        } catch (RuntimeException ex) {
            com.ssk.context.TenantContext.clear();
            throw ex;
        }
    }
}
