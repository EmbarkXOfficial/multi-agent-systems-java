package com.sample.multiagents.parallel;

public record CheckResult(
        String check,
        String checkBy,
        boolean passed,
        String reason,
        long millis
) {
}
