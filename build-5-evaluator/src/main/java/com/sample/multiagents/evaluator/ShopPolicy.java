package com.sample.multiagents.evaluator;

final class ShopPolicy {
    static final String TEXT = """
            Shop policy:
            - Items can be returned within 30 days of delivery. To start a return, the customer replies to this email
              and we send the return instructions.
            - Every product has a 1-year warranty. Faulty items are repaired or replaced for free.
            - Warranty claims are started by replying to this email with a photo of the fault.
            - Order IDs look like O-1001.
            """;

    private ShopPolicy() {
    }
}
