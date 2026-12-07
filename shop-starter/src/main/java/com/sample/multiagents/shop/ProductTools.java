package com.sample.multiagents.shop;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class ProductTools {

    private final ShopData shopData;

    public ProductTools(ShopData shopData) {
        this.shopData = shopData;
    }

    @Tool(description = "Find a product by name. Returns its price, stock level, the most you can buy in one order, and a description.")
    public String findProduct(@ToolParam(description = "The product name, for example Coffee Maker") String name) {
        return shopData.findProduct(name)
                .map(product -> "%s: $%.2f, %d in stock, max %d per order, %s".formatted(
                        product.name(), product.price(), product.inStock(),
                        product.maxPerOrder(), product.description()))
                .orElse("No product found matching " + name);
    }
}
