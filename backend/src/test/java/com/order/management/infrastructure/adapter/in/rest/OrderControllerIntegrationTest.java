package com.order.management.infrastructure.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderStatus;
import com.order.management.domain.port.in.CreateOrderUseCase;
import com.order.management.domain.port.in.GetOrderUseCase;
import com.order.management.domain.port.in.UpdateOrderStatusUseCase;
import com.order.management.infrastructure.adapter.in.rest.dto.CreateOrderRequest;
import com.order.management.infrastructure.adapter.in.rest.dto.OrderItemRequest;
import com.order.management.infrastructure.adapter.in.rest.dto.OrderResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for OrderController REST API
 * Uses @WebMvcTest for lightweight controller testing
 */
@WebMvcTest(OrderController.class)
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateOrderUseCase createOrderUseCase;

    @MockBean
    private GetOrderUseCase getOrderUseCase;

    @MockBean
    private UpdateOrderStatusUseCase updateOrderStatusUseCase;

    @MockBean
    private OrderDtoMapper mapper;

    @Test
    void shouldCreateOrder() throws Exception {
        
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerName("John Doe");
        request.setCustomerEmail("john@example.com");

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId("product-1");
        item.setProductName("Laptop");
        item.setQuantity(1);
        item.setPrice(1299.99);
        request.setItems(Collections.singletonList(item));

        Order mockOrder = Order.builder()
            .id("order-123")
            .customerName("John Doe")
            .customerEmail("john@example.com")
            .status(OrderStatus.PENDING)
            .totalAmount(1299.99)
            .createdAt(LocalDateTime.now())
            .build();

        when(mapper.toDomain(any(CreateOrderRequest.class))).thenReturn(mockOrder);
        when(createOrderUseCase.execute(any(Order.class))).thenReturn(mockOrder);
        when(mapper.toResponse(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            OrderResponse response = new OrderResponse();
            response.setId(order.getId());
            response.setCustomerName(order.getCustomerName());
            response.setCustomerEmail(order.getCustomerEmail());
            response.setStatus(order.getStatus());
            response.setTotalAmount(order.getTotalAmount());
            return response;
        });

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value("order-123"))
            .andExpect(jsonPath("$.customerName").value("John Doe"))
            .andExpect(jsonPath("$.customerEmail").value("john@example.com"))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.totalAmount").value(1299.99));
    }

    @Test
    void shouldGetAllOrders() throws Exception {

        LocalDateTime now = LocalDateTime.now();
        Order order1 = Order.builder()
            .id("order-1")
            .customerName("John Doe")
            .customerEmail("john@example.com")
            .status(OrderStatus.PENDING)
            .totalAmount(100.0)
            .createdAt(now.minusHours(2))
            .build();

        Order order2 = Order.builder()
            .id("order-2")
            .customerName("Jane Smith")
            .customerEmail("jane@example.com")
            .status(OrderStatus.CONFIRMED)
            .totalAmount(200.0)
            .createdAt(now.minusHours(1)) 
            .build();

        List<Order> orders = Arrays.asList(order1, order2);
        when(getOrderUseCase.executeGetAll()).thenReturn(orders);

        when(mapper.toResponse(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            OrderResponse response = new OrderResponse();
            response.setId(order.getId());
            response.setCustomerName(order.getCustomerName());
            response.setStatus(order.getStatus());
            return response;
        });

        mockMvc.perform(get("/api/orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value("order-2")) // Newer order first
            .andExpect(jsonPath("$[1].id").value("order-1")); // Older order second
    }

    @Test
    void shouldGetOrderById() throws Exception {

        String orderId = "order-123";
        Order mockOrder = Order.builder()
            .id(orderId)
            .customerName("John Doe")
            .customerEmail("john@example.com")
            .status(OrderStatus.PENDING)
            .totalAmount(1299.99)
            .createdAt(LocalDateTime.now())
            .build();

        when(getOrderUseCase.execute(orderId)).thenReturn(mockOrder);
        when(mapper.toResponse(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            OrderResponse response = new OrderResponse();
            response.setId(order.getId());
            response.setCustomerName(order.getCustomerName());
            response.setStatus(order.getStatus());
            return response;
        });

        mockMvc.perform(get("/api/orders/{id}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(orderId))
            .andExpect(jsonPath("$.customerName").value("John Doe"))
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldUpdateOrderStatus() throws Exception {
        
        String orderId = "order-123";
        OrderStatus newStatus = OrderStatus.CONFIRMED;

        Order updatedOrder = Order.builder()
            .id(orderId)
            .customerName("John Doe")
            .customerEmail("john@example.com")
            .status(newStatus)
            .totalAmount(1299.99)
            .createdAt(LocalDateTime.now())
            .build();

        when(updateOrderStatusUseCase.execute(eq(orderId), eq(newStatus)))
            .thenReturn(updatedOrder);

        when(mapper.toResponse(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            OrderResponse response = new OrderResponse();
            response.setId(order.getId());
            response.setStatus(order.getStatus());
            return response;
        });

        String requestBody = "{\"status\":\"CONFIRMED\"}";

        
        mockMvc.perform(patch("/api/orders/{id}/status", orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(orderId))
            .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void shouldGetOrdersByCustomerEmail() throws Exception {
       
        String customerEmail = "john@example.com";
        Order order = Order.builder()
            .id("order-1")
            .customerName("John Doe")
            .customerEmail(customerEmail)
            .status(OrderStatus.PENDING)
            .totalAmount(100.0)
            .createdAt(LocalDateTime.now())
            .build();

        when(getOrderUseCase.executeGetByCustomerEmail(customerEmail))
            .thenReturn(Collections.singletonList(order));

        when(mapper.toResponse(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            OrderResponse response = new OrderResponse();
            response.setCustomerEmail(o.getCustomerEmail());
            return response;
        });

        
        mockMvc.perform(get("/api/orders/customer/{email}", customerEmail))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].customerEmail").value(customerEmail));
    }
}
