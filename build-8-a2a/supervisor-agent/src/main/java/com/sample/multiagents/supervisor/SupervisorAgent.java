package com.sample.multiagents.supervisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * Same supervisor as Build 2.
 * It doesn't know, or care, that its specialists are in other services.
 */
@Component
public class SupervisorAgent {

    private static final Logger log = LoggerFactory.getLogger(SupervisorAgent.class);

    private static final String INSTRUCTIONS = """
            You are the support supervisor for an online shop.
            You do not know any order or policy details yourself.
            Ask the right specialist for each part of the customer's message.
            If the message has several questions, ask each specialist that is needed.
            Then write one short, friendly reply that combines their answers.
            If a specialist is unavailable, answer the parts you can and say which part has to wait.
            """;

    private final ChatClient chatClient;
    private final RemoteSpecialistTools remoteSpecialistTools;

    public SupervisorAgent(ChatClient.Builder chatClientBuilder, RemoteSpecialistTools remoteSpecialistTools) {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS).build();
        this.remoteSpecialistTools = remoteSpecialistTools;
    }

    public String handle(String message) {
        log.info("[SupervisorAgent] received: {}", message);
        return chatClient.prompt()
                .user(message)
                .tools(remoteSpecialistTools)
                .call()
                .content();
    }
}