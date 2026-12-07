package com.sample.multiagents.router;

import com.sample.multiagents.specialists.ProductsAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class TriageAgent {
    private static final Logger log = LoggerFactory.getLogger(TriageAgent.class);

    private static final String INSTRUCTIONS = """
            You sort customer messages for an online shop into one category:
            - ORDERS: order status, tracking, shipping, delivery
            - RETURNS: returning an item, refunds, cancellations
            - PRODUCTS: product details, prices, stock
            - UNKNOWN: anything else
            If the message covers several categories, pick the one it asks about first.
            Give a one-sentence reason for your choice.
            """;

    private final ChatClient chatClient;


    public TriageAgent(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS)
                .build();
    }

    public Triage classify(String message) {
        Triage triage = chatClient.prompt()
                .user(message)
                .call()
                .entity(Triage.class);
        log.info("[TriageAgent] working on: {}", message);
        return triage;
    }
}
