package com.order.management.domain.service;

import com.order.management.domain.exception.InvalidOrderException;
import com.order.management.domain.exception.OrderNotFoundException;
import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderStatus;
import com.order.management.domain.port.in.CreateOrderUseCase;
import com.order.management.domain.port.in.GetOrderUseCase;
import com.order.management.domain.port.in.UpdateOrderStatusUseCase;
import com.order.management.domain.port.out.EventPublisher;
import com.order.management.domain.port.out.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Domain Service: Implements all order-related use cases
 * This is the core business logic implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService implements CreateOrderUseCase, GetOrderUseCase, UpdateOrderStatusUseCase {

    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;

    // CreateOrderUseCase implementation
    @Override
    public Order execute(Order order) {
        log.info("Creating new order for customer: {}", order.getCustomerEmail());

        try {
            order.validateOrder();

            order.setId(UUID.randomUUID().toString());
            order.setStatus(OrderStatus.PENDING);
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            order.calculateTotalAmount();

            Order savedOrder = orderRepository.save(order);
            log.info("Order created successfully with id: {}", savedOrder.getId());

            eventPublisher.publishOrderCreated(savedOrder);
            log.info("Order created event published for order: {}", savedOrder.getId());

            return savedOrder;

        } catch (IllegalArgumentException e) {
            log.error("Invalid order data: {}", e.getMessage());
            throw new InvalidOrderException("Invalid order: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error creating order", e);
            throw new RuntimeException("Failed to create order: " + e.getMessage(), e);
        }
    }

    // GetOrderUseCase  - retrieve by ID
    public Order execute(String orderId) {
        log.info("Retrieving order with id: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Override
    public List<Order> executeGetAll() {
        log.info("Retrieving all orders");
        return orderRepository.findAll();
    }

    @Override
    public List<Order> executeGetByCustomerEmail(String email) {
        log.info("Retrieving orders for customer: {}", email);
        return orderRepository.findByCustomerEmail(email);
    }

    @Override
    public List<Order> executeGetByStatus(OrderStatus status) {
        log.info("Retrieving orders with status: {}", status);
        return orderRepository.findByStatus(status);
    }

    // UpdateOrderStatusUseCase implementation
    @Override
    public Order execute(String orderId, OrderStatus newStatus) {
        log.info("Updating order {} status to {}", orderId, newStatus);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        order.updateStatus(newStatus);

        Order updatedOrder = orderRepository.save(order);
        log.info("Order status updated successfully for order: {}", orderId);

        // Publish event
        if (newStatus == OrderStatus.CANCELLED) {
            eventPublisher.publishOrderCancelled(updatedOrder);
        } else {
            eventPublisher.publishOrderUpdated(updatedOrder);
        }
        log.info("Order status change event published for order: {}", orderId);

        return updatedOrder;
    }
}
