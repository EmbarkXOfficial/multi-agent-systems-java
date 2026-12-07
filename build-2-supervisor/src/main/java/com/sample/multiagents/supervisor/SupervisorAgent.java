package com.sample.multiagents.supervisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class SupervisorAgent {
    private static final Logger log = LoggerFactory.getLogger(SupervisorAgent.class);

    private static final String INSTRUCTIONS = """
            You are the support supervisor for an online shop.
            You do not know any order, product or policy details yourself.
            Ask the right specialist for each part of the customer's message.
            If the message has several questions, ask each specialist that is needed.
            Then write one short, friendly reply that combines their answers.
            If no specialist fits, say you can only help with orders, returns and products.
            """;

    private final ChatClient chatClient;
    private final SpecialistTools specialistTools;

    public SupervisorAgent(ChatClient.Builder chatClientBuilder, SpecialistTools specialistTools) {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS)
                .build();;
        this.specialistTools = specialistTools;
    }

    public String handle(String message) {
        log.info("[SupervisorAgent] working on: {}", message);
        return chatClient.prompt()
                .user(message)
                .tools(specialistTools)
                .call()
                .content();
    }
}
