package com.order.management.infrastructure.adapter.in.rest;

import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderStatus;
import com.order.management.domain.port.in.CreateOrderUseCase;
import com.order.management.domain.port.in.GetOrderUseCase;
import com.order.management.domain.port.in.UpdateOrderStatusUseCase;
import com.order.management.infrastructure.adapter.in.rest.dto.CreateOrderRequest;
import com.order.management.infrastructure.adapter.in.rest.dto.OrderResponse;
import com.order.management.infrastructure.adapter.in.rest.dto.UpdateOrderStatusRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST adapter (driving adapter)
 * Translates HTTP requests to domain use case calls
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;
    private final OrderDtoMapper mapper;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("Received create order request for customer: {}", request.getCustomerEmail());

        Order order = mapper.toDomain(request);
        Order createdOrder = createOrderUseCase.execute(order);
        OrderResponse response = mapper.toResponse(createdOrder);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        log.info("Received get all orders request");

        List<Order> orders = getOrderUseCase.executeGetAll();
        List<OrderResponse> response = orders.stream()
                .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt())) 
                .map(mapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String id) {
        log.info("Received get order request for id: {}", id);

        Order order = getOrderUseCase.execute(id);
        OrderResponse response = mapper.toResponse(order);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/customer/{email}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomerEmail(@PathVariable String email) {
        log.info("Received get orders by customer email request: {}", email);

        List<Order> orders = getOrderUseCase.executeGetByCustomerEmail(email);
        List<OrderResponse> response = orders.stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        log.info("Received update order status request for id: {} to status: {}", id, request.getStatus());

        Order updatedOrder = updateOrderStatusUseCase.execute(id, request.getStatus());
        OrderResponse response = mapper.toResponse(updatedOrder);

        return ResponseEntity.ok(response);
    }
}
