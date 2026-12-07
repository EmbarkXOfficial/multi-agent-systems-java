package com.sample.multiagents.parallel;

import com.sample.multiagents.shop.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class GiftMessageAgent {

        private static final Logger log = LoggerFactory.getLogger(GiftMessageAgent.class);

    private static final String INSTRUCTIONS = """
            You check gift messages that an online shop will print and send with a parcel.
            Fail the check if the message is threatening, abusive, hateful or sexual,
            or if it contains personal data such as card numbers or passwords.
            Friendly, funny or emotional messages are fine.
            Give a one-sentence reason.
            """;

        private final ChatClient chatClient;


        public GiftMessageAgent(ChatClient.Builder chatClientBuilder ) {
            this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS)
                    .build();
        }

        public Verdict check(String giftMessage) {
            log.info("[GiftMessageAgent] {}", Thread.currentThread());
            return chatClient.prompt()
                    .user("Gift message:" + giftMessage)
                    .call()
                    .entity(Verdict.class);
        }
}
