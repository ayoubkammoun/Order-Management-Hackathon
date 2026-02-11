package com.order.management.domain.port.in;

import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderStatus;

/**
 * Use Case Port: Update order status
 * This is a driving port (input port) that defines the contract for updating order status
 */
public interface UpdateOrderStatusUseCase {
    Order execute(String orderId, OrderStatus newStatus);
}
