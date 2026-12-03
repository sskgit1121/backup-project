package com.ssk.inventory.service;

import com.ssk.inventory.dto.InventoryRequest;
import com.ssk.inventory.dto.InventoryResponse;

import java.util.List;

public interface InventoryService {

    InventoryResponse createInventory(InventoryRequest request);

    boolean isInStock(String skuCode, int quantity);

    List<InventoryResponse> getAllInventory();

    InventoryResponse deductStock(String skuCode, Integer quantity);

    InventoryResponse restoreStock(String skuCode, Integer quantity);

    InventoryResponse adjustStock(InventoryRequest request);
}
