package com.sample.multiagents.supervisor;

import com.sample.multiagents.specialists.OrdersAgent;
import com.sample.multiagents.specialists.ProductsAgent;
import com.sample.multiagents.specialists.ReturnsAgent;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class SpecialistTools {

    private final OrdersAgent ordersAgent;
    private final ReturnsAgent returnsAgent;
    private final ProductsAgent productsAgent;


    public SpecialistTools(OrdersAgent ordersAgent, ReturnsAgent returnsAgent, ProductsAgent productsAgent) {
        this.ordersAgent = ordersAgent;
        this.returnsAgent = returnsAgent;
        this.productsAgent = productsAgent;
    }

    @Tool(description = "Ask the orders specialist about order status, tracking, shipping or delivery")
    public String askOrdersAgent(@ToolParam(description = "The question, including any order id") String question) {
        return ordersAgent.answer(question);
    }


    @Tool(description = "Ask the returns specialist whether an item can be returned, or about refunds and cancellations")
    public String askReturnsAgent(@ToolParam(description = "The question, including any order id") String question) {
        return returnsAgent.answer(question);
    }


    @Tool(description = "Ask the products specialist about product details, prices or stock")
    public String askProductsAgent(@ToolParam(description = "The question, including the product name") String question) {
        return productsAgent.answer(question);
    }
}
