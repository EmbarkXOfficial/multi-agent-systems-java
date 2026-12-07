package com.sample.multiagents.evaluator;

public record Attempt(
        int tryNumber,
        String draft,
        int score,
        String feedback
) {
}
