package com.sample.multiagents.pipeline;

import com.sample.multiagents.shop.Order;
import com.sample.multiagents.shop.ShopData;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/pipeline")
public class PipelineController {
    private final IntakeAgent intakeAgent;
    private final ReasonAgent reasonAgent;
    private final ReplyWriterAgent replyWriterAgent;
    private final ReturnRules returnRules;
    private final ShopData shopData;

    public PipelineController(IntakeAgent intakeAgent, ReasonAgent reasonAgent, ReplyWriterAgent replyWriterAgent, ReturnRules returnRules, ShopData shopData) {
        this.intakeAgent = intakeAgent;
        this.reasonAgent = reasonAgent;
        this.replyWriterAgent = replyWriterAgent;
        this.returnRules = returnRules;
        this.shopData = shopData;
    }

    @GetMapping("/return")
    public PipelineResult processReturn(@RequestParam String message){
        ReturnRequest request = intakeAgent.read(message);

        if (request.orderId() == null || request.orderId().isBlank()) {
            CustomerReply askForId = new CustomerReply(
                    "We need your order ID",
                    "Happy to help with your return. Could you please share your Order ID? It looks like O-1002."
            );
            return new PipelineResult(request, null, null, askForId);
        }

        Optional<Order> order = shopData.findOrder(request.orderId());
        if (order.isEmpty()) {
            CustomerReply notFound = new CustomerReply(
                    "We couldn't find that order",
                    "We couldn't find order " + request.orderId() + ". Could you check the order ID and send it again?");
            return new PipelineResult(request, null, null, notFound);
        }

        ReasonCheck reasonCheck = reasonAgent.classify(request);
        EligibilityDecision decision = returnRules.decide(
                order.get(), reasonCheck.type()
        );
        CustomerReply reply = replyWriterAgent.write(request, decision);

        return new PipelineResult(request, reasonCheck,
                decision, reply);
    }
}
