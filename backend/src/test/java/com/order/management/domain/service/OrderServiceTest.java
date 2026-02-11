package com.order.management.domain.service;

import com.order.management.domain.exception.InvalidOrderException;
import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderItem;
import com.order.management.domain.model.OrderStatus;
import com.order.management.domain.port.out.EventPublisher;
import com.order.management.domain.port.out.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    private Order validOrder;

    @BeforeEach
    void setUp() {
        OrderItem item = OrderItem.builder()
                .productName("Product 1")
                .quantity(2)
                .price(10.0)
                .build();

        validOrder = Order.builder()
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .items(Arrays.asList(item))
                .build();
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order createdOrder = orderService.execute(validOrder);

        assertNotNull(createdOrder.getId());
        assertEquals(OrderStatus.PENDING, createdOrder.getStatus());
        assertEquals(20.0, createdOrder.getTotalAmount());
        assertNotNull(createdOrder.getCreatedAt());
        assertNotNull(createdOrder.getUpdatedAt());

        verify(orderRepository, times(1)).save(any(Order.class));
        verify(eventPublisher, times(1)).publishOrderCreated(any(Order.class));
    }

    @Test
    void shouldThrowExceptionForInvalidOrder() {
        
        validOrder.setCustomerEmail("invalid-email");

        assertThrows(InvalidOrderException.class, () -> orderService.execute(validOrder));
        verify(orderRepository, never()).save(any(Order.class));
        verify(eventPublisher, never()).publishOrderCreated(any(Order.class));
    }
}
