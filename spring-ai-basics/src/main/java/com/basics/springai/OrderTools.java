package com.basics.springai;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderTools {

    private final Map<String, String> orders = Map.of(
            "O-1001", "Wireless Headphones, $129.99, SHIPPED, not delivered yet",
            "O-1002", "Running Shoes, $89.50, DELIVERED 10 days ago");

    @Tool(description = "Look up an order by its ID, for example O-1001. " +
            "Returns the product, price and status.")
    public String lookUpOrder(@ToolParam(description = "The order ID, for example O-1001") String orderId) {
        return orders.getOrDefault(orderId.trim().toUpperCase(), "No order with id: " + orderId);
    }
}
