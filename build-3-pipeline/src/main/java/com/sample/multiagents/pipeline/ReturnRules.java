package com.sample.multiagents.pipeline;

import com.sample.multiagents.shop.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class ReturnRules {
    private static final Logger log = LoggerFactory.getLogger(ReturnRules.class);

    private static final int RETURN_DAYS = 30;
    private static final int WARRANTY_DAYS = 365;

    public EligibilityDecision decide(Order order, ReasonType reason) {
        EligibilityDecision decision = apply(order, reason);
        return decision;
    }

    private EligibilityDecision apply(Order order, ReasonType reason) {
        if (order.deliveredOn() == null) {
            return new EligibilityDecision(Resolution.NOT_ELIGIBLE,
                    0,
                    "Not delivered yet, so it can't be returned. It can be cancelled instead.");
        }

        long days = ChronoUnit.DAYS.between(order.deliveredOn(), LocalDate.now());

        if (days <= RETURN_DAYS) {
            return new EligibilityDecision(Resolution.REFUND,
                    order.price(),
                    "Delivered %d days ago, within the %d-day return window.".formatted(days, RETURN_DAYS));
        }
        if (reason == ReasonType.FAULTY && days <= WARRANTY_DAYS) {
            return new EligibilityDecision(Resolution.FREE_REPAIR_OR_REPLACEMENT, 0,
                    "Delivered %d days ago, past the %d-day return window, but a fault is covered by the 1-year warranty."
                            .formatted(days, RETURN_DAYS));
        }
        return new EligibilityDecision(Resolution.NOT_ELIGIBLE, 0,
                "Delivered %d days ago, past the %d-day return window.".formatted(days, RETURN_DAYS));
    }

}
