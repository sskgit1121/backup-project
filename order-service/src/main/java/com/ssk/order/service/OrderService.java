package com.ssk.order.service;

import com.ssk.context.TenantContext;
import com.ssk.order.client.InventoryClient;
import com.ssk.order.client.ProductClient;
import com.ssk.order.dto.OrderRequest;
import com.ssk.order.dto.OrderResponse;
import com.ssk.order.model.Order;
import com.ssk.order.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final ProductClient productClient;

    public OrderService(OrderRepository orderRepository, InventoryClient inventoryClient, ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
        this.productClient = productClient;
    }

    @CircuitBreaker(name = "inventoryServiceBreaker", fallbackMethod = "inventoryFallback")
    @Retry(name = "orderRetry")
    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        if (request == null || request.quantity() <= 0) {
            throw new IllegalArgumentException("Order quantity must be greater than zero");
        }

        ProductClient.ProductResponse product = productClient.getProductById(request.productId());
        if (product == null) {
            throw new NoSuchElementException("Product code " + request.productId() + " does not exist in catalog.");
        }

        boolean isItemInStock = inventoryClient.isInStock(request.skuCode(), request.quantity());
        if (!isItemInStock) {
            throw new IllegalArgumentException("Requested quantity for SKU " + request.skuCode() + " is out of stock.");
        }

        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setSkuCode(request.skuCode());
        order.setQuantity(request.quantity());
        BigDecimal totalCalculatedPrice = product.price().multiply(BigDecimal.valueOf(request.quantity()));
        order.setPrice(totalCalculatedPrice);

        Order saved = orderRepository.save(order);
        return OrderResponse.from(
                saved,
                "CONFIRMED",
                "Order placed successfully. Tracking ID: " + saved.getOrderNumber()
        );
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        String tenantId = TenantContext.requireTenantId();
        Order order = orderRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new NoSuchElementException("Order not found with id: " + id));
        return OrderResponse.from(order, "CONFIRMED", "Order retrieved");
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        String tenantId = TenantContext.requireTenantId();
        return orderRepository.findAllByTenantId(tenantId).stream()
                .map(order -> OrderResponse.from(order, "CONFIRMED", null))
                .toList();
    }

    public OrderResponse inventoryFallback(OrderRequest request, Throwable throwable) {
        return new OrderResponse(
                null,
                TenantContext.getTenantId(),
                null,
                request != null ? request.skuCode() : null,
                request != null ? request.quantity() : 0,
                BigDecimal.ZERO,
                "DELAYED",
                "Order processing delayed: downstream service unavailable (" + throwable.getMessage() + ")"
        );
    }
}
