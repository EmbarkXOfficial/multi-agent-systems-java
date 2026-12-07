package com.sample.multiagents.evaluator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

@Component
public class WriterAgent {

    private static final Logger log = LoggerFactory.getLogger(WriterAgent.class);

    private static final String INSTRUCTIONS = """
            You write replies to customer complaints for an online shop.
            Use only the order facts you are given. The customer may get details wrong.
            Be warm and calm, even if the customer is angry.
            Explain clearly what the customer can do next.
            Reply with the email text only.

            """ + ShopPolicy.TEXT;

    private final ChatClient chatClient;


    public WriterAgent(ChatClient.Builder chatBuilder) {
        this.chatClient = chatBuilder.defaultSystem(INSTRUCTIONS)
                .build();
    }

    public ChatResponse write(String complaint, String orderFacts, Attempt previous) {

        String task = previous == null
                ? "Order facts:\n%s\n\nCustomer complaint:\n%s".formatted(orderFacts, complaint)
                : """
                  Order facts:
                  %s

                  Customer complaint:
                  %s

                  Your previous draft:
                  %s

                  The reviewer gave it %d/10 and said:
                  %s

                  Write an improved reply.
                  """.formatted(orderFacts, complaint, previous.draft(), previous.score(), previous.feedback());

        log.info("[WriterAgent] writing {}", previous == null ? "first draft" : "try " + (previous.tryNumber() + 1));
        return chatClient.prompt()
                .user(task)
                .call()
                .chatResponse();
    }
}
