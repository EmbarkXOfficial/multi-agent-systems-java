package com.sample.multiagents.approval;

import com.sample.multiagents.shop.Order;
import com.sample.multiagents.shop.ShopData;
import org.apache.juli.logging.Log;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.NoSuchElementException;

@Service
public class RefundWorkflow {
    private static final Logger log
            = LoggerFactory.getLogger(RefundWorkflow.class);

    private static final double APPROVAL_LIMIT = 500.00;
    private static final int RETURN_DAYS = 30;
    private static final int WARRANTY_DAYS = 365;

    private final ReasonAgent reasonAgent;
    private final MessageWriterAgent messageWriterAgent;
    private final RefundRequestRepository repository;
    private final ShopData shopData;

    public RefundWorkflow(ReasonAgent reasonAgent, MessageWriterAgent messageWriterAgent, RefundRequestRepository repository, ShopData shopData) {
        this.reasonAgent = reasonAgent;
        this.messageWriterAgent = messageWriterAgent;
        this.repository = repository;
        this.shopData = shopData;
    }

    public RefundRequest start(String orderId, String reason) {
        Order order = shopData.findOrder(orderId)
                .orElseThrow(() -> new NoSuchElementException("No order found with ID: " + orderId));

        ReasonCheck reasonCheck = reasonAgent.classify(order.product(), reason);
        PolicyResult policy = checkPolicy(order, reasonCheck.type());
        RefundRequest refund =
                new RefundRequest(orderId, order.price(), reason,
                        reasonCheck.type(), policy.explanation());

        if (!policy.allowed()) {
            refund.decide(RefundStatus.REJECTED, "RefundWorkflow",
                    messageWriterAgent.write(refund, RefundStatus.REJECTED, policy.explanation()));
        } else if (order.price() <= APPROVAL_LIMIT) {
            refund.decide(RefundStatus.REFUNDED, "RefundWorkflow",
                    messageWriterAgent.write(refund, RefundStatus.REFUNDED, policy.explanation()));
        } else {
            refund.waitForApproval();
            log.info("[RefundWorkflow] {} is ${}, over the ${} limit: paused for approval",
                    orderId, order.price(), APPROVAL_LIMIT);
        }
        return repository.save(refund);
    }

    public RefundRequest approve(Long refundId, String manager) {
        return resume(refundId, RefundStatus.REFUNDED, manager);
    }

    public RefundRequest reject(Long refundId, String manager) {
        return resume(refundId, RefundStatus.REJECTED, manager);
    }

    private RefundRequest resume(Long refundId, RefundStatus outcome, String manager) {
        RefundRequest refund = repository.findById(refundId)
                .orElseThrow(() -> new NoSuchElementException("No refund found with id: " + refundId));

        if (refund.getStatus() != RefundStatus.WAITING_FOR_APPROVAL) {
            throw new IllegalStateException("Refund " + refundId + " is not waiting for approval");
        }
        String reason = outcome == RefundStatus.REFUNDED
                ? "A manager reviewed the refund and approved it."
                : "A manager reviewed the refund and did not approve it.";
        refund.decide(outcome, manager,
                messageWriterAgent.write(refund, outcome, reason));
        return repository.save(refund);
    }


    public PolicyResult checkPolicy(Order order, ReasonType reason) {
        if (order.deliveredOn() == null) {
            return new PolicyResult(false, "The order is not delivered yet. It can be cancelled instead.");
        }
        long days = ChronoUnit.DAYS.between(order.deliveredOn(), LocalDate.now());
        if (days <= RETURN_DAYS) {
            return new PolicyResult(true, "Delivered %d days ago, within the %d-day window.".formatted(days, RETURN_DAYS));
        }
        if (reason == ReasonType.FAULTY && days <= WARRANTY_DAYS) {
            return new PolicyResult(true, "Delivered %d days ago, but a fault is covered by the 1-year warranty.".formatted(days));
        }
        return new PolicyResult(false, "Delivered %d days ago, past the %d-day window, and not a fault.".formatted(days, RETURN_DAYS));
    }
}


