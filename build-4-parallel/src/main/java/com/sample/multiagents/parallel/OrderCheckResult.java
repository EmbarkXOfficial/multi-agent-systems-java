package com.sample.multiagents.parallel;

import java.util.List;

public record OrderCheckResult(
        String decision,
        List<CheckResult> checks,
        long totalMillis,
        long millisIfRunOneByOne
) {
}
