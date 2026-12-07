package com.sample.multiagents.parallel;

import com.sample.multiagents.shop.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class FraudAgent {

        private static final Logger log = LoggerFactory.getLogger(FraudAgent.class);

    private static final String INSTRUCTIONS = """
            You check new orders for signs of fraud in an online shop.
            VIP customers have a good history.
            Read the payment method, delivery address and delivery note, and look for warning signs such as:
            - paying with gift cards or crypto
            - a freight forwarder or a different address from usual
            - pressure to ship urgently, or asking to leave the parcel somewhere unattended
            One small thing alone is fine. Fail the check when several warning signs appear together.
            Give a one-sentence reason.
            """;

        private final ChatClient chatClient;


        public FraudAgent(ChatClient.Builder chatClientBuilder ) {
            this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS)
                    .build();
        }

        public Verdict check(NewOrder order, Customer customer) {
            log.info("[FraudAgent] {}", Thread.currentThread());
            return chatClient.prompt()
                    .user("""
                      Customer: %s (%s)
                      Order: %d x %s
                      Payment method: %s
                      Delivery address: %s
                      Delivery note: %s
                      """.formatted(customer.name(), customer.vip() ? "VIP" : "regular customer",
                            order.quantity(), order.product(),
                            order.paymentMethod(), order.deliveryAddress(), order.deliveryNote()))
                    .call()
                    .entity(Verdict.class);
        }
}
