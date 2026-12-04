package com.ssk.inventory.controller;

import com.ssk.dto.ApiResponse;
import com.ssk.inventory.dto.InventoryRequest;
import com.ssk.inventory.dto.InventoryResponse;
import com.ssk.inventory.dto.StockHoldResponse;
import com.ssk.inventory.service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/erp/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('inventory:write', 'internal:service')")
    public ResponseEntity<ApiResponse<InventoryResponse>> createInventory(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Inventory created", inventoryService.createInventory(request)));
    }

    @PostMapping("/deduct/{sku}/{quantity}")
    @PreAuthorize("hasAnyAuthority('inventory:write', 'internal:service')")
    public ResponseEntity<ApiResponse<InventoryResponse>> deductInventory(
            @PathVariable("sku") @NotBlank(message = "SKU is required") String sku,
            @PathVariable("quantity") @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {
        return ResponseEntity.ok(ApiResponse.ok("Stock deducted", inventoryService.deductStock(sku, quantity)));
    }

    @PostMapping("/restore/{sku}/{quantity}")
    @PreAuthorize("hasAnyAuthority('inventory:write', 'internal:service')")
    public ResponseEntity<ApiResponse<InventoryResponse>> restoreInventory(
            @PathVariable("sku") @NotBlank(message = "SKU is required") String sku,
            @PathVariable("quantity") @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {
        return ResponseEntity.ok(ApiResponse.ok("Stock restored", inventoryService.restoreStock(sku, quantity)));
    }

    @GetMapping("/check")
    @PreAuthorize("hasAnyAuthority('inventory:read', 'internal:service')")
    public ResponseEntity<ApiResponse<Boolean>> isInStock(
            @RequestParam("skuCode") @NotBlank(message = "skuCode is required") String skuCode,
            @RequestParam("quantity") @Min(value = 0, message = "Quantity cannot be negative") int quantity) {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.isInStock(skuCode, quantity)));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('inventory:read', 'internal:service')")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> fetchAllStock() {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getAllInventory()));
    }

    @PostMapping("/adjust")
    @PreAuthorize("hasAnyAuthority('inventory:write', 'internal:service')")
    public ResponseEntity<ApiResponse<InventoryResponse>> modifyStock(@Valid @RequestBody InventoryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Stock adjusted", inventoryService.adjustStock(request)));
    }

    @PostMapping("/hold/{sku}/{quantity}")
    @PreAuthorize("hasAnyAuthority('inventory:write', 'internal:service')")
    public ResponseEntity<ApiResponse<StockHoldResponse>> createHold(
            @PathVariable("sku") @NotBlank(message = "SKU is required") String sku,
            @PathVariable("quantity") @Min(value = 1, message = "Quantity must be at least 1") Integer quantity,
            @RequestParam(value = "ttlSeconds", defaultValue = "300") long ttlSeconds) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Stock held", inventoryService.createHold(sku, quantity, ttlSeconds)));
    }

    @PostMapping("/hold/{id}/confirm")
    @PreAuthorize("hasAnyAuthority('inventory:write', 'internal:service')")
    public ResponseEntity<ApiResponse<StockHoldResponse>> confirmHold(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Hold confirmed, stock deducted",
                inventoryService.confirmHold(id)));
    }

    @PostMapping("/hold/{id}/release")
    @PreAuthorize("hasAnyAuthority('inventory:write', 'internal:service')")
    public ResponseEntity<ApiResponse<StockHoldResponse>> releaseHold(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Hold released",
                inventoryService.releaseHold(id)));
    }

    @GetMapping("/holds")
    @PreAuthorize("hasAnyAuthority('inventory:read', 'internal:service')")
    public ResponseEntity<ApiResponse<List<StockHoldResponse>>> getAllHolds() {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getAllHolds()));
    }
}
