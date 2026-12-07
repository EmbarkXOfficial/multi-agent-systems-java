package com.sample.multiagents.shop;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CustomerTools {

    private final ShopData shopData;

    public CustomerTools(ShopData shopData) {
        this.shopData = shopData;
    }

    @Tool(description = "Look up a customer by their ID, for example C-1. Returns their name, email and whether they are a VIP.")
    public String lookupCustomer(@ToolParam(description = "The customer ID, for example C-1") String customerId) {
        return shopData.findCustomer(customerId)
                .map(customer -> "Customer %s: %s, %s, %s".formatted(
                        customer.id(), customer.name(), customer.email(),
                        customer.vip() ? "VIP" : "regular customer"))
                .orElse("No customer found with ID " + customerId);
    }
}
