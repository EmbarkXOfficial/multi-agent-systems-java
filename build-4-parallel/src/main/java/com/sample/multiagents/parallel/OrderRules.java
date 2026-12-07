package com.sample.multiagents.parallel;

import com.openai.core.Check;
import com.sample.multiagents.shop.Product;
import com.sample.multiagents.shop.ShopData;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class OrderRules {

    private final ShopData shopData;

    public OrderRules(ShopData shopData) {
        this.shopData = shopData;
    }

    public CheckResult stock(NewOrder order) {
        Optional<Product> product = shopData.findProduct(order.product());
        if (product.isEmpty()) {
            return new CheckResult("stock", "JAVA", false, "Unknown Product: " + order.product(), 0);
        }

        int inStock = product.get().inStock();
        boolean passed = inStock >= order.quantity();
        return new CheckResult("stock", "JAVA",
                passed, "%d ordered, %d in stock".formatted(order.quantity(), inStock), 0);
    }

    public CheckResult orderLimit(NewOrder order) {
        Optional<Product> product = shopData.findProduct(order.product());
        if (product.isEmpty()) {
            return new CheckResult("orderLimit", "JAVA", false, "Unknown product: " + order.product(), 0);
        }
        int max = product.get().maxPerOrder();
        boolean passed = order.quantity() <= max;
        return new CheckResult("orderLimit", "JAVA", passed,
                "%d ordered, max %d per order".formatted(order.quantity(), max), 0);
    }
}
