package com.order.management.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OrderItem domain model
 */
class OrderItemTest {

    @Test
    void validate_withValidItem_shouldNotThrowException() {
        OrderItem item = new OrderItem("prod-1", "Valid Product", 5, 25.0);

        assertDoesNotThrow(item::validate);
    }

    @Test
    void validate_withNullProductName_shouldThrowException() {
        OrderItem item = new OrderItem("prod-1", null, 5, 25.0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                item::validate
        );
        assertEquals("Product name is required", exception.getMessage());
    }

    @Test
    void validate_withZeroQuantity_shouldThrowException() {

        OrderItem item = new OrderItem("prod-1", "Product", 0, 25.0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                item::validate
        );
        assertEquals("Quantity must be positive", exception.getMessage());
    }

    @Test
    void validate_withNegativePrice_shouldThrowException() {
        OrderItem item = new OrderItem("prod-1", "Product", 5, -10.0);

       
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                item::validate
        );
        assertEquals("Price must be positive", exception.getMessage());
    }

    @Test
    void calculateSubtotal_shouldReturnCorrectValue() {
        OrderItem item = new OrderItem("prod-1", "Product", 4, 12.5);

        
        double subtotal = item.calculateSubtotal();

        
        assertEquals(50.0, subtotal); 
    }
}
