package com.sample.multiagents.router;

import com.sample.multiagents.specialists.OrdersAgent;
import com.sample.multiagents.specialists.ProductsAgent;
import com.sample.multiagents.specialists.ReturnsAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/router")
public class RouterController {
    private final TriageAgent triageAgent;
    private final OrdersAgent ordersAgent;
    private final ReturnsAgent returnsAgent;
    private final ProductsAgent productsAgent;

    public RouterController(TriageAgent triageAgent, OrdersAgent ordersAgent, ReturnsAgent returnsAgent, ProductsAgent productsAgent) {
        this.triageAgent = triageAgent;
        this.ordersAgent = ordersAgent;
        this.returnsAgent = returnsAgent;
        this.productsAgent = productsAgent;
    }

    @GetMapping("/ask")
    public RouterResponse ask(@RequestParam String message) {
        Triage triage = triageAgent.classify(message);

        String answer = switch (triage.category()) {
            case ORDERS -> ordersAgent.answer(message);
            case RETURNS -> returnsAgent.answer(message);
            case PRODUCTS -> productsAgent.answer(message);
            case UNKNOWN -> "Sorry, I can only help with orders, returns and products.";
        };

        return new RouterResponse(triage.category(), triage.reason(), answer);
    }

}
