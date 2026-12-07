package com.sample.multiagents.evaluator;

import com.sample.multiagents.shop.OrderTools;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/evaluator")
public class EvaluatorController {

    private static final int PASS_SCORE = 8;
    private static final int MAX_TRIES = 3;
    private static final int TOKEN_BUDGET = 10_000;

    private final WriterAgent writerAgent;
    private final ReviewerAgent reviewerAgent;
    private final OrderTools orderTools;

    public EvaluatorController(WriterAgent writerAgent, ReviewerAgent reviewerAgent, OrderTools orderTools) {
        this.writerAgent = writerAgent;
        this.reviewerAgent = reviewerAgent;
        this.orderTools = orderTools;
    }

    @GetMapping("/reply")
    public EvaluatorResult reply(@RequestParam String orderId,
                                 @RequestParam String complaint) {
        String orderFacts = orderTools.lookupOrder(orderId);
        List<Attempt> attempts = new ArrayList<>();
        Attempt last = null;
        int tokensUsed = 0;

        for (int tryNumber = 1; tryNumber <= MAX_TRIES; tryNumber++) {
            ChatResponse draftResponse = writerAgent.write(complaint, orderFacts, last);
            String draft = draftResponse.getResult().getOutput().getText();

            ResponseEntity<ChatResponse, Review> reviewResponse
                    = reviewerAgent.review(complaint, orderFacts, draft);
            Review review = reviewResponse.getEntity();
            tokensUsed += tokens(reviewResponse.response());

            last = new Attempt(tryNumber, draft, review.score(), review.feedback());
            attempts.add(last);

            if (review.score() >= PASS_SCORE)
                return new EvaluatorResult(draft, true, "APPROVED",
                        tryNumber, tokensUsed, attempts);

            if (tokensUsed >= TOKEN_BUDGET)
                return new EvaluatorResult(draft, false, "TOKEN_BUDGET_REACHED",
                        tryNumber, tokensUsed, attempts);
        }

        return new EvaluatorResult(last.draft(), false, "MAX_TRIES_REACHED",
                MAX_TRIES, tokensUsed, attempts);

    }

    private int tokens(ChatResponse response) {
        Usage usage = response.getMetadata().getUsage();
        return usage == null || usage.getTotalTokens() == null
                ? 0
                : usage.getTotalTokens();
    }
}
