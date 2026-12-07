package com.sample.multiagents.pipeline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class ReplyWriterAgent {

    private static final Logger log = LoggerFactory.getLogger(ReplyWriterAgent.class);

    private static final String INSTRUCTIONS = """
            You write short, friendly replies to customers of an online shop about their return.
            Use only the facts you are given. Do not add new promises or numbers.
            - REFUND: the return is approved. Once we receive the item, the money goes back to the original payment method within 5 business days.
            - FREE_REPAIR_OR_REPLACEMENT: it is past the return window, but the 1-year warranty covers a free repair or replacement. Ask them to reply with a photo of the fault to start the claim.
            - NOT_ELIGIBLE: explain why kindly.
            """;

    private final ChatClient chatClient;


    public ReplyWriterAgent(ChatClient.Builder chatClientBuilder ) {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS)
                .build();
    }

    public CustomerReply write(ReturnRequest request, EligibilityDecision decision) {
        String handoff = "Item: %s%nResolution: %s%nRefund amount: $%.2f%nExplanation: %s".formatted(
                request.item(), decision.resolution(), decision.refundAmount(), decision.explanation());


        CustomerReply reply = chatClient.prompt()
                .user(handoff)
                .call()
                .entity(CustomerReply.class);
        log.info("[ReplyWriterAgent] {}", reply.subject());
        return reply;
    }
}
