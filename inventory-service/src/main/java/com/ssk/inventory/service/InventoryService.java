package com.ssk.inventory.service;

import com.ssk.inventory.dto.InventoryRequest;
import com.ssk.inventory.dto.InventoryResponse;
import com.ssk.inventory.dto.StockHoldResponse;

import java.util.List;

public interface InventoryService {

    InventoryResponse createInventory(InventoryRequest request);

    boolean isInStock(String skuCode, int quantity);

    List<InventoryResponse> getAllInventory();

    InventoryResponse deductStock(String skuCode, Integer quantity);

    InventoryResponse restoreStock(String skuCode, Integer quantity);

    InventoryResponse adjustStock(InventoryRequest request);

    StockHoldResponse createHold(String skuCode, int quantity, long ttlSeconds);

    StockHoldResponse confirmHold(Long holdId);

    StockHoldResponse releaseHold(Long holdId);

    java.util.List<StockHoldResponse> getAllHolds();
}
