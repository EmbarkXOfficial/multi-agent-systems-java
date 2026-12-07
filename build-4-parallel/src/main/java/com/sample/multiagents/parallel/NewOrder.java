package com.sample.multiagents.parallel;

public record NewOrder(
        String customerId,
        String product,
        int quantity,
        String paymentMethod,
        String deliveryAddress,
        String deliveryNote,
        String giftMessage
) {
}
