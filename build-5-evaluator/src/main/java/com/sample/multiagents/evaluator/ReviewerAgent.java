package com.sample.multiagents.evaluator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

@Component
public class ReviewerAgent {

    private static final Logger log = LoggerFactory.getLogger(ReviewerAgent.class);

    private static final String INSTRUCTIONS = """
            You review replies to customer complaints for an online shop.
            Check the facts in the reply against the order facts and the policy you are given.
            Be strict. Score the reply from 1 to 10 using these rules:
            - Any wrong fact (date, price, order status, what the policy allows): score 4 or lower.
            - Any step, timeline, fee or service not in the policy (for example labels, receipts,
              packaging rules or a number of days the policy doesn't state): score 5 or lower.
            - Calling the customer by an ID code or a placeholder like [Customer] instead of "Hi there": lose 2 points.
            - Longer than 120 words: lose 2 points.
            - Otherwise judge tone (warm and calm) and whether the next step is clear.
            8 or more means the reply is good enough to send.
            Give short, specific feedback that names each problem. Do not rewrite the reply.

            """ + ShopPolicy.TEXT;

    private final ChatClient chatClient;


    public ReviewerAgent(ChatClient.Builder chatBuilder) {
        this.chatClient = chatBuilder.defaultSystem(INSTRUCTIONS)
                .build();
    }

    public ResponseEntity<ChatResponse, Review> review(String complaint, String orderFacts, String draft) {
        ResponseEntity<ChatResponse, Review> result = chatClient.prompt()
                .user("Order facts:\n%s\n\nCustomer complaint:\n%s\n\nReply to review:\n%s".formatted(orderFacts, complaint, draft))
                .call()
                .responseEntity(Review.class);

        log.info("[ReviewerAgent] score {}/10: {}", result.entity().score(), result.entity().feedback());

        return result;
    }
}
