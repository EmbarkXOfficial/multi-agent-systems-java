package com.sample.multiagents.evaluator;

import java.util.List;

public record EvaluatorResult(
        String finalReply,
        boolean approved,
        String stopReason,
        int tries,
        int tokensUsed,
        List<Attempt> attempts
) {
}
