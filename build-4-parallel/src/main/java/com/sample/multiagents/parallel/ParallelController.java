package com.sample.multiagents.parallel;

import com.openai.core.Check;
import com.sample.multiagents.shop.Customer;
import com.sample.multiagents.shop.ShopData;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/parallel")
public class ParallelController {
    private final OrderRules orderRules;
    private final ShopData shopData;
    private final FraudAgent fraudAgent;
    private final GiftMessageAgent giftMessageAgent;

    public ParallelController(OrderRules orderRules, ShopData shopdata, ShopData shopData, FraudAgent fraudAgent, GiftMessageAgent giftMessageAgent) {
        this.orderRules = orderRules;
        this.shopData = shopData;
        this.fraudAgent = fraudAgent;
        this.giftMessageAgent = giftMessageAgent;
    }

    @PostMapping("/check")
    public OrderCheckResult check(@RequestBody NewOrder order) throws ExecutionException, InterruptedException {
        long start = System.currentTimeMillis();

        List<CheckResult> checks = new ArrayList<>(
                List.of(orderRules.stock(order), orderRules.orderLimit(order))
        );

        if (!allPassed(checks)) {
            return result("HOLD_FOR_REVIEW", checks, start);
        }

        Customer customer = shopData.findCustomer(order.customerId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown customer: " + order.customerId()));

        boolean hasGiftMessage = order.giftMessage() != null
                && !order.giftMessage().isBlank();

//        checks.add(timed("fraud", () -> fraudAgent.check(order, customer)));
//        checks.add(hasGiftMessage
//                ? timed("giftMessage", () -> giftMessageAgent.check(order.giftMessage()))
//                : new CheckResult("giftMessage", "JAVA", true, "No gift message, nothing to check", 0));

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<CheckResult> fraud = executor.submit(
                    () -> timed("fraud", () -> fraudAgent.check(order, customer))
            );

            Future<CheckResult> gift = hasGiftMessage
                    ? executor.submit(() -> timed("giftMessage", () -> giftMessageAgent.check(order.giftMessage())))
                    : null;

            checks.add(fraud.get());
            checks.add(gift != null
                    ? gift.get()
                    : new CheckResult("giftMessage", "JAVA", true, "No gift message, nothing to check", 0) );

        }

        return result(allPassed(checks) ? "APPROVE" : "HOLD_FOR_REVIEW",
                checks, start);
    }

    private CheckResult timed(String check, Supplier<Verdict> agentCall) {
        long start = System.currentTimeMillis();
        Verdict verdict = agentCall.get();
        return new CheckResult(check, "AI", verdict.passed(),
                verdict.reason(), System.currentTimeMillis() - start);
    }

    private OrderCheckResult result(String decision, List<CheckResult> checks,
                                    long start) {
        long oneByOne = checks.stream().mapToLong(CheckResult::millis).sum();
        return new OrderCheckResult(decision, checks, System.currentTimeMillis() - start, oneByOne);
    }

    private boolean allPassed(List<CheckResult> checks) {
        return checks.stream().allMatch(CheckResult::passed);
    }
}
