package com.sample.multiagents.shop;

public record Customer(
        String id,
        String name,
        String email,
        boolean vip
) {
}
