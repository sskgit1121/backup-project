package com.ssk.order.service;

import com.ssk.order.dto.OrderRequest;
import com.ssk.order.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrder(OrderRequest request);

    OrderResponse getOrderById(Long id);

    List<OrderResponse> getAllOrders();
}
