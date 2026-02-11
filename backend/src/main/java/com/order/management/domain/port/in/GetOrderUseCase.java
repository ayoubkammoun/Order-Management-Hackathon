package com.order.management.domain.port.in;

import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderStatus;

import java.util.List;

/**
 * Use Case Port: Retrieve orders
 * This is a driving port (input port) that defines the contract for retrieving orders
 */
public interface GetOrderUseCase {
    Order execute(String orderId);
    List<Order> executeGetAll();
    List<Order> executeGetByCustomerEmail(String email);
    List<Order> executeGetByStatus(OrderStatus status);
}
