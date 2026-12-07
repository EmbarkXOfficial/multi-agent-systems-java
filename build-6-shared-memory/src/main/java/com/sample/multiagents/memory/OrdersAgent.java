package com.sample.multiagents.memory;

import com.sample.multiagents.shop.OrderTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrdersAgent {

    private static final Logger log = LoggerFactory.getLogger(OrdersAgent.class);

    private static final String INSTRUCTIONS = """
            You are the orders specialist for an online shop.
            You answer questions about order status and shipping.
            First read the case file to see what other agents already know about this customer.
            Use the lookupOrder tool to get real order details. Never guess.
            If the customer tells you something other teams should know
            (they are upset, something went wrong before, a preference), add a short note to the case file.
            The case file is internal. Never mention it, or any notes, to the customer.
            You can only look things up and explain. Never promise to do something later or offer an action yourself, like cancelling an order or sending a label.
            Keep the answer short and friendly.
            """;
    private final ChatClient chatClient;
    private final OrderTools orderTools;
    private final CaseFileTools caseFileTools;

    public OrdersAgent(ChatClient.Builder chatClientBuilder, OrderTools orderTools, CaseFileTools caseFileTools) {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS).build();
        this.orderTools = orderTools;
        this.caseFileTools = caseFileTools;
    }

    public String answer(String customerId, String question) {
        log.info("[OrdersAgent] customer {}: {}", customerId, question);
        return chatClient.prompt()
                .user(question)
                .tools(orderTools, caseFileTools)
                .toolContext(Map.of(
                        CaseFileTools.CUSTOMER_ID, customerId,
                        CaseFileTools.AGENT, "OrdersAgent"
                ))
                .call()
                .content();
    }
}
