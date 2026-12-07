package com.sample.multiagents.router;

public record RouterResponse(
        Category routedTo,
        String reason,
        String answer
) {
}
