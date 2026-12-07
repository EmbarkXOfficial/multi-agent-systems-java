package com.sample.multiagents.shop;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * A tiny in-memory shop, shared by every build in this course.
 * <p>
 * Delivery dates are relative to today, so the return-window examples
 * give the same answer whenever you run them.
 */
@Component
public class ShopData {

    private final List<Customer> customers = List.of(
            new Customer("C-1", "Ava Patel", "ava@example.com", true),
            new Customer("C-2", "Ben Carter", "ben@example.com", false)
    );

    private final List<Order> orders = List.of(
            new Order("O-1001", "C-1", "Wireless Headphones", 129.99, "SHIPPED", null),
            new Order("O-1002", "C-1", "Running Shoes", 89.50, "DELIVERED", LocalDate.now().minusDays(10)),
            new Order("O-1003", "C-2", "Coffee Maker", 59.00, "DELIVERED", LocalDate.now().minusDays(45)),
            new Order("O-1004", "C-2", "Yoga Mat", 25.00, "PROCESSING", null),
            new Order("O-1005", "C-1", "Laptop", 1200.00, "DELIVERED", LocalDate.now().minusDays(5))
    );

    private final List<Product> products = List.of(
            new Product("Wireless Headphones", 129.99, 12, 5, "Noise cancelling, 30 hour battery"),
            new Product("Running Shoes", 89.50, 0, 2, "Lightweight road running shoes"),
            new Product("Coffee Maker", 59.00, 5, 2, "12 cup drip coffee maker with timer"),
            new Product("Yoga Mat", 25.00, 40, 10, "6mm non-slip mat"),
            new Product("Laptop", 1200.00, 3, 1, "14 inch, 16GB RAM, 512GB SSD")
    );

    public Optional<Customer> findCustomer(String customerId) {
        return customers.stream()
                .filter(customer -> customer.id().equalsIgnoreCase(customerId.trim()))
                .findFirst();
    }

    public Optional<Order> findOrder(String orderId) {
        return orders.stream()
                .filter(order -> order.id().equalsIgnoreCase(orderId.trim()))
                .findFirst();
    }

    public Optional<Product> findProduct(String name) {
        String search = name.trim().toLowerCase();
        return products.stream()
                .filter(product -> product.name().toLowerCase().contains(search))
                .findFirst();
    }
}
