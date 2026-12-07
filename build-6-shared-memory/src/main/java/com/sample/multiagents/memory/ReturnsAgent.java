package com.sample.multiagents.memory;

import com.sample.multiagents.shop.OrderTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

@Component
public class ReturnsAgent {

    private static final String INSTRUCTIONS = """
            You are the returns specialist for an online shop.
            You answer questions about returns and refunds.
            
            Return policy:
            - Items can be returned within 30 days of delivery.
            - Orders that are not delivered yet cannot be returned.
            - If the case file shows the customer is upset or has had problems, offer free return shipping.
            
            Use only this policy. Never add steps, conditions or details that are not in it.
            
            Today's date is {today}.
            First read the case file to see what other agents already know about this customer.
            Use the lookupOrder tool to check the delivery date. Never guess.
            If you learn something other teams should know, add a short note to the case file.
            The case file is internal. Never mention it, or any notes, to the customer.
            You can only look things up and explain. Never promise to do something later or offer an action yourself, like cancelling an order or sending a label.
            Keep the answer short and friendly.
            """;

    private static final Logger log = LoggerFactory.getLogger(ReturnsAgent.class);

    private final ChatClient chatClient;
    private final OrderTools orderTools;
    private final CaseFileTools caseFileTools;

    public ReturnsAgent(ChatClient.Builder chatClientBuilder, OrderTools orderTools, CaseFileTools caseFileTools) {
        this.chatClient = chatClientBuilder.build();
        this.orderTools = orderTools;
        this.caseFileTools = caseFileTools;
    }

    public String answer(String customerId, String question) {
        log.info("[ReturnsAgent] customer {}: {}", customerId, question);
        return chatClient.prompt()
                .system(system -> system.text(INSTRUCTIONS)
                        .param("today", LocalDate.now().toString()))
                .user(question)
                .tools(orderTools, caseFileTools)
                .toolContext(Map.of(
                        CaseFileTools.CUSTOMER_ID, customerId,
                        CaseFileTools.AGENT, "ReturnsAgent"
                ))
                .call()
                .content();
    }

}