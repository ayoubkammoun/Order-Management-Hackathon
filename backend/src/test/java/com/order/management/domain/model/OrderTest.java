package com.order.management.domain.model;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Order domain model
 */
class OrderTest {

    @Test
    void calculateTotalAmount_withMultipleItems_shouldReturnCorrectTotal() {
        
        OrderItem item1 = new OrderItem("prod-1", "Product1", 2, 10.0);
        OrderItem item2 = new OrderItem("prod-2", "Product2", 3, 15.0);
        
        Order order = Order.builder()
                .customerName("John Doe")
                .customerEmail("john@example.com")
                .items(Arrays.asList(item1, item2))
                .build();

        
        order.calculateTotalAmount();

        
        assertEquals(65.0, order.getTotalAmount()); 
    }

    @Test
    void calculateTotalAmount_withSingleItem_shouldReturnCorrectTotal() {
        
        OrderItem item = new OrderItem("prod-1", "Product1", 5, 20.0);
        Order order = Order.builder()
                .customerName("Jane Doe")
                .customerEmail("jane@example.com")
                .items(Collections.singletonList(item))
                .build();

        
        order.calculateTotalAmount();

        
        assertEquals(100.0, order.getTotalAmount());
    }

    @Test
    void calculateTotalAmount_withEmptyItems_shouldReturnZero() {
        
        Order order = Order.builder()
                .customerName("Test User")
                .customerEmail("test@example.com")
                .items(Collections.emptyList())
                .build();

        
        order.calculateTotalAmount();

        
        assertEquals(0.0, order.getTotalAmount());
    }

    @Test
    void validate_withValidOrder_shouldNotThrowException() {
        
        OrderItem item = new OrderItem("prod-1", "Product1", 2, 10.0);
        Order order = Order.builder()
                .customerName("Valid Customer")
                .customerEmail("valid@example.com")
                .items(Collections.singletonList(item))
                .build();

        
        assertDoesNotThrow(order::validateOrder);
    }

    @Test
    void validate_withNullCustomerName_shouldThrowException() {
        
        OrderItem item = new OrderItem("prod-1", "Product1", 2, 10.0);
        Order order = Order.builder()
                .customerName(null)
                .customerEmail("test@example.com")
                .items(Collections.singletonList(item))
                .build();

        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                order::validateOrder
        );
        assertEquals("Customer name is required", exception.getMessage());
    }

    @Test
    void validate_withInvalidEmail_shouldThrowException() {
        
        OrderItem item = new OrderItem("prod-1", "Product1", 2, 10.0);
        Order order = Order.builder()
                .customerName("Test User")
                .customerEmail("invalid-email")
                .items(Collections.singletonList(item))
                .build();

        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                order::validateOrder
        );
        assertEquals("Invalid email format", exception.getMessage());
    }

    @Test
    void validate_withEmptyItems_shouldThrowException() {
        
        Order order = Order.builder()
                .customerName("Test User")
                .customerEmail("test@example.com")
                .items(Collections.emptyList())
                .build();

        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                order::validateOrder
        );
        assertEquals("Order must contain at least one item", exception.getMessage());
    }

    @Test
    void validate_withNullItems_shouldThrowException() {
        
        Order order = Order.builder()
                .customerName("Test User")
                .customerEmail("test@example.com")
                .items(null)
                .build();

        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                order::validateOrder
        );
        assertEquals("Order must contain at least one item", exception.getMessage());
    }
}
