package com.sample.multiagents.shop;

import java.time.LocalDate;

/**
 * One customer order. deliveredOn is null until the order arrives.
 */
public record Order(
        String id,
        String customerId,
        String product,
        double price,
        String status,
        LocalDate deliveredOn
) {
}
