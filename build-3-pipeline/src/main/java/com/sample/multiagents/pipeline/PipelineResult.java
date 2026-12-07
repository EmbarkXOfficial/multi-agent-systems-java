package com.sample.multiagents.pipeline;

public record PipelineResult(
        ReturnRequest returnRequest,
        ReasonCheck reasonCheck,
        EligibilityDecision decision,
        CustomerReply reply
) {
}
