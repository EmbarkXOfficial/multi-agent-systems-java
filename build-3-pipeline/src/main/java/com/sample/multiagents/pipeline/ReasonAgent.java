package com.sample.multiagents.pipeline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class ReasonAgent {

    private static final Logger log = LoggerFactory.getLogger(ReasonAgent.class);

    private static final String INSTRUCTIONS = """
            You classify why a customer wants to return an item.
            - FAULTY: the item is broken, damaged, defective or stopped working.
            - CHANGE_OF_MIND: anything else, for example it doesn't fit, they don't like it, or they changed their mind.
            Give a one-sentence explanation.
            """;

    private final ChatClient chatClient;


    public ReasonAgent(ChatClient.Builder chatClientBuilder ) {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS)
                .build();
    }

    public ReasonCheck classify(ReturnRequest request) {
        ReasonCheck check = chatClient.prompt()
                .user("Item: %s%nReason: %s".formatted(request.item(), request.reason()))
                .call()
                .entity(ReasonCheck.class);
        log.info("[ReasonAgent] {}", check);
        return check;
    }
}
