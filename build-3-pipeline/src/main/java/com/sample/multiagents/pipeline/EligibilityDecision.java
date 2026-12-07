package com.sample.multiagents.pipeline;

public record EligibilityDecision(
        Resolution resolution,
        double refundAmount,
        String explanation
) {
}
