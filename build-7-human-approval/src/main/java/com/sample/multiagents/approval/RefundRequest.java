package com.sample.multiagents.approval;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class RefundRequest {
    @Id
    @GeneratedValue
    private Long id;
    private String orderId;

    private double amount;

    @Column(length = 2000)
    private String reason;

    @Enumerated(EnumType.STRING)
    private ReasonType reasonType;

    @Enumerated(EnumType.STRING)
    private RefundStatus status;

    @Column(length = 2000)
    private String explanation;
    private String decidedBy;

    @Column(length = 4000)
    private String customerMessage;
    private Instant createdAt;

    protected RefundRequest() {
    }

    public RefundRequest(String orderId, double amount, String reason, ReasonType reasonType, String explanation) {
        this.orderId = orderId;
        this.amount = amount;
        this.reason = reason;
        this.reasonType = reasonType;
        this.explanation = explanation;
        this.createdAt = Instant.now();
    }

    public void decide(RefundStatus status, String decidedBy, String customerMessage) {
        this.status = status;
        this.decidedBy = decidedBy;
        this.customerMessage = customerMessage;
    }

    public void waitForApproval() {
        this.status = RefundStatus.WAITING_FOR_APPROVAL;
    }

    public double getAmount() {
        return amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCustomerMessage() {
        return customerMessage;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public String getExplanation() {
        return explanation;
    }

    public Long getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getReason() {
        return reason;
    }

    public ReasonType getReasonType() {
        return reasonType;
    }

    public RefundStatus getStatus() {
        return status;
    }
}
