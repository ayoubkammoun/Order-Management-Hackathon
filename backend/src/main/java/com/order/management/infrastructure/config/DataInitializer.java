package com.order.management.infrastructure.config;

import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderItem;
import com.order.management.domain.model.OrderStatus;
import com.order.management.domain.model.Product;
import com.order.management.domain.port.out.OrderRepository;
import com.order.management.domain.port.out.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Initializes the database with sample orders on application startup
 * Useful for development, testing, and demos
 *
 * Can be disabled by setting app.data.init.enabled=false in application.properties
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.data.init.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private List<Product> products;

    @Override
    public void run(String... args) {
        log.info("🔄 Checking if database initialization is needed...");

        // Initialize products first
        initializeProducts();

        // Load products for order creation
        products = productRepository.findAll();
        if (products.isEmpty()) {
            log.warn("⚠️ No products found. Cannot create sample orders.");
            return;
        }

        // Check if orders already exist
        List<Order> existingOrders = orderRepository.findAll();
        if (!existingOrders.isEmpty()) {
            log.info("✅ Database already contains {} orders. Skipping order initialization.", existingOrders.size());
            return;
        }

        log.info("📦 Initializing database with sample orders...");

        // Sample Order 1: Pending order
        Order order1 = createOrder(
            "John Doe",
            "john.doe@example.com",
            OrderStatus.PENDING,
            Arrays.asList(
                createItemFromProduct("Laptop", 1),
                createItemFromProduct("Wireless Mouse", 2),
                createItemFromProduct("USB-C Cable", 3)
            )
        );

        // Sample Order 2: Confirmed order
        Order order2 = createOrder(
            "Jane Smith",
            "jane.smith@example.com",
            OrderStatus.CONFIRMED,
            Arrays.asList(
                createItemFromProduct("Mechanical Keyboard", 1),
                createItemFromProduct("Monitor 27 inch", 1)
            )
        );

        // Sample Order 3: Processing order
        Order order3 = createOrder(
            "Mike Johnson",
            "mike.johnson@example.com",
            OrderStatus.PROCESSING,
            Arrays.asList(
                createItemFromProduct("Headset Gaming", 1),
                createItemFromProduct("Webcam HD", 1),
                createItemFromProduct("USB-C Cable", 2)
            )
        );

        // Sample Order 4: Shipped order
        Order order4 = createOrder(
            "Sarah Williams",
            "sarah.williams@example.com",
            OrderStatus.SHIPPED,
            Arrays.asList(
                createItemFromProduct("Desk Lamp LED", 2),
                createItemFromProduct("Wireless Mouse", 1)
            )
        );

        // Sample Order 5: Delivered order
        Order order5 = createOrder(
            "David Brown",
            "david.brown@example.com",
            OrderStatus.DELIVERED,
            Arrays.asList(
                createItemFromProduct("Office Chair", 1),
                createItemFromProduct("Desk Lamp LED", 1)
            )
        );

        // Save all orders
        List<Order> sampleOrders = Arrays.asList(order1, order2, order3, order4, order5);

        int count = 0;
        for (Order order : sampleOrders) {
            try {
                Order saved = orderRepository.save(order);
                count++;
                log.info("✅ Created order #{} - {} ({}) - Total: ${}",
                    count, saved.getCustomerName(), saved.getStatus(),
                    String.format("%.2f", saved.getTotalAmount()));
            } catch (Exception e) {
                log.error("❌ Failed to create order for {}: {}", order.getCustomerEmail(), e.getMessage());
            }
        }

        log.info("🎉 Database initialization completed! {} sample orders created.", count);
        log.info("📊 Order status distribution:");
        log.info("   - PENDING: 1 order");
        log.info("   - CONFIRMED: 1 order");
        log.info("   - PROCESSING: 1 order");
        log.info("   - SHIPPED: 1 order");
        log.info("   - DELIVERED: 1 order");
    }

    private Order createOrder(String name, String email, OrderStatus status, List<OrderItem> items) {
        LocalDateTime now = LocalDateTime.now();

        Order order = Order.builder()
            .id(UUID.randomUUID().toString()) // Generate UUID like the API does
            .customerName(name)
            .customerEmail(email)
            .items(items)
            .status(status)
            .createdAt(now.minusDays(getRandomDays(status)))
            .updatedAt(now.minusHours(getRandomHours(status)))
            .build();

        // Calculate total amount
        order.calculateTotalAmount();

        return order;
    }

    private OrderItem createItemFromProduct(String productName, int quantity) {
        Product product = products.stream()
            .filter(p -> p.getName().equals(productName))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productName));

        return OrderItem.builder()
            .productId(product.getId())
            .productName(product.getName())
            .quantity(quantity)
            .price(product.getPrice().doubleValue())
            .build();
    }

    /**
     * Generate realistic creation dates based on order status
     */
    private int getRandomDays(OrderStatus status) {
        return switch (status) {
            case PENDING -> 0;          // Today
            case CONFIRMED -> 1;        // Yesterday
            case PROCESSING -> 2;       // 2 days ago
            case SHIPPED -> 3;          // 3 days ago
            case DELIVERED -> 5;        // 5 days ago
            case CANCELLED -> 1;        // Yesterday
        };
    }

    /**
     * Generate realistic update times based on order status
     */
    private int getRandomHours(OrderStatus status) {
        return switch (status) {
            case PENDING -> 2;          // 2 hours ago
            case CONFIRMED -> 6;        // 6 hours ago
            case PROCESSING -> 12;      // 12 hours ago
            case SHIPPED -> 24;         // 1 day ago
            case DELIVERED -> 48;       // 2 days ago
            case CANCELLED -> 4;        // 4 hours ago
        };
    }

    private void initializeProducts() {
        // Check if products already exist
        List<Product> existingProducts = productRepository.findAll();
        if (!existingProducts.isEmpty()) {
            log.info("✅ Database already contains {} products. Skipping product initialization.", existingProducts.size());
            return;
        }

        log.info("🛍️ Initializing database with sample products...");

        List<Product> sampleProducts = Arrays.asList(
            Product.builder().name("Laptop").quantity(50).price(BigDecimal.valueOf(1299.99)).build(),
            Product.builder().name("Wireless Mouse").quantity(150).price(BigDecimal.valueOf(29.99)).build(),
            Product.builder().name("Mechanical Keyboard").quantity(80).price(BigDecimal.valueOf(159.99)).build(),
            Product.builder().name("Monitor 27 inch").quantity(40).price(BigDecimal.valueOf(349.99)).build(),
            Product.builder().name("USB-C Cable").quantity(200).price(BigDecimal.valueOf(15.99)).build(),
            Product.builder().name("Webcam HD").quantity(100).price(BigDecimal.valueOf(79.99)).build(),
            Product.builder().name("Headset Gaming").quantity(75).price(BigDecimal.valueOf(89.99)).build(),
            Product.builder().name("Desk Lamp LED").quantity(120).price(BigDecimal.valueOf(34.99)).build(),
            Product.builder().name("Office Chair").quantity(30).price(BigDecimal.valueOf(299.99)).build(),
            Product.builder().name("Tablet 10 inch").quantity(60).price(BigDecimal.valueOf(349.99)).build()
        );

        int count = 0;
        for (Product product : sampleProducts) {
            try {
                Product saved = productRepository.save(product);
                count++;
                log.info("✅ Created product #{} - {} (Qty: {}, Price: ${})",
                    count, saved.getName(), saved.getQuantity(),
                    String.format("%.2f", saved.getPrice()));
            } catch (Exception e) {
                log.error("❌ Failed to create product {}: {}", product.getName(), e.getMessage());
            }
        }

        log.info("🎉 Product initialization completed! {} sample products created.", count);
    }
}
