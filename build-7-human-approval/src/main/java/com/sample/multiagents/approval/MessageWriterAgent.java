package com.sample.multiagents.approval;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class MessageWriterAgent {
    private static final Logger log = LoggerFactory.getLogger(MessageWriterAgent.class);
    private final ChatClient chatClient;

    private static final String INSTRUCTIONS = """
            You write short, friendly messages to customers of an online shop about their refund.
            Use only the facts you are given. Do not add new promises or numbers.
            If refunded, say the money goes back to the original payment method within 5 business days.
            """;

    public MessageWriterAgent(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS).build();
    }

    public String write(RefundRequest refund, RefundStatus status, String reason) {
        log.info("[MessageWriterAgent] writing {} message for {}", status, refund.getOrderId());
        return chatClient.prompt()
                .user("Order: %s%nAmount: $%.2f%nOutcome: %s%nReason: %s".formatted(
                        refund.getOrderId(), refund.getAmount(), status, reason))
                .call()
                .content();
    }
}
