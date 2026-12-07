package com.sample.multiagents.memory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class CaseNote {
    @Id
    @GeneratedValue
    private Long id;
    private String customerId;
    private String agent;

    @Column(length = 1000)
    private String note;
    private Instant createdAt;

    protected CaseNote() {
    }

    public CaseNote(String customerId, String agent, String note) {
        this.customerId = customerId;
        this.agent = agent;
        this.note = note;
        this.createdAt = Instant.now();
    }

    public String getAgent() {
        return agent;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCustomerId() {
        return customerId;
    }

    public Long getId() {
        return id;
    }

    public String getNote() {
        return note;
    }
}
