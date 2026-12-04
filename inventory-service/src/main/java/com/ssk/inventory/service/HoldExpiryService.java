package com.ssk.inventory.service;

import com.ssk.inventory.model.StockHold;
import com.ssk.inventory.repository.StockHoldRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Scheduler entry point — runs with NO tenant context so the Hibernate tenant
 * filter stays disabled and the scan sees holds across all tenants. Each hold
 * is then expired by {@link StockHoldExpiryWorker} in its own transaction with
 * the correct tenant bound.
 */
@Service
public class HoldExpiryService {

    private static final Logger log = LoggerFactory.getLogger(HoldExpiryService.class);

    private final StockHoldRepository stockHoldRepository;
    private final StockHoldExpiryWorker worker;

    public HoldExpiryService(StockHoldRepository stockHoldRepository,
                             StockHoldExpiryWorker worker) {
        this.stockHoldRepository = stockHoldRepository;
        this.worker = worker;
    }

    public int expireDueHolds() {
        List<StockHold> due = stockHoldRepository.findByStatusAndExpiresAtBefore(
                StockHold.Status.HELD, Instant.now());
        int expired = 0;
        for (StockHold hold : due) {
            try {
                if (worker.expireOne(hold.getId(), hold.getTenantId())) {
                    expired++;
                }
            } catch (Exception ex) {
                log.error("Failed to expire stock hold {}: {}", hold.getId(), ex.getMessage());
            }
        }
        return expired;
    }
}
