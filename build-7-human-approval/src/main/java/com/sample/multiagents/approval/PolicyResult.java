package com.sample.multiagents.approval;

public record PolicyResult(
        boolean allowed,
        String explanation
) {
}
