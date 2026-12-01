package com.ssk.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @GetMapping("/api/v1/erp/inventory/check")
    boolean isInStock(@RequestParam("skuCode") String skuCode, @RequestParam("quantity") int quantity);
}
