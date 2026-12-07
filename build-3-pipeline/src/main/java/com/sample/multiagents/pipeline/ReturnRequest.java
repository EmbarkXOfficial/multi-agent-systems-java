package com.sample.multiagents.pipeline;

public record ReturnRequest(
        String orderId,
        String item,
        String reason
) {
}
