package com.ssk.inventory.controller;

import com.ssk.inventory.dto.InventoryRequest;
import com.ssk.inventory.dto.InventoryResponse;
import com.ssk.inventory.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/erp/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('inventory:write')")
    public ResponseEntity<InventoryResponse> createInventory(@RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createInventory(request));
    }

    @PostMapping("/deduct/{sku}/{quantity}")
    @PreAuthorize("hasAuthority('inventory:write')")
    public ResponseEntity<Map<String, Object>> deductInventory(
            @PathVariable("sku") String sku,
            @PathVariable("quantity") Integer quantity) {
        InventoryResponse updated = inventoryService.deductStock(sku, quantity);

        Map<String, Object> response = new HashMap<>();
        response.put("sku", sku);
        response.put("deductedQty", quantity);
        response.put("remainingStock", updated.quantity());
        response.put("status", "SUCCESS");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/test-header")
    public ResponseEntity<String> testHeader(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return ResponseEntity.ok("Received Authorization Header: " + authHeader);
    }

    @GetMapping("/check")
    @PreAuthorize("hasAuthority('inventory:read')")
    public boolean isInStock(
            @RequestParam("skuCode") String skuCode,
            @RequestParam("quantity") int quantity) {
        return inventoryService.isInStock(skuCode, quantity);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('inventory:read')")
    public List<InventoryResponse> fetchAllStock() {
        return inventoryService.getAllInventory();
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAuthority('inventory:write')")
    public ResponseEntity<InventoryResponse> modifyStock(@RequestBody InventoryRequest adjustmentPayload) {
        return ResponseEntity.ok(inventoryService.adjustStock(adjustmentPayload));
    }
}
