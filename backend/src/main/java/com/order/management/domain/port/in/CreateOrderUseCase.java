package com.order.management.domain.port.in;

import com.order.management.domain.model.Order;

/**
 * Use Case Port: Create a new order
 * This is a driving port (input port) that defines the contract for creating orders
 */
public interface CreateOrderUseCase {
    Order execute(Order order);
}
