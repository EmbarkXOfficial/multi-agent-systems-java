package com.basics.springai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BasicsController {
    private final ChatClient chatClient;
    private final OrderTools orderTools;
    private final OrderAgent orderAgent;

    public BasicsController(ChatClient.Builder chatClientBuilder,
                            OrderTools orderTools, OrderAgent orderAgent) {
        this.chatClient = chatClientBuilder.build();
        this.orderTools = orderTools;
        this.orderAgent = orderAgent;
    }

    @GetMapping("/api/chat")
    public String chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }


    @GetMapping("/api/orders")
    public String orders(@RequestParam String message) {
        return chatClient.prompt()
                .system("You help customers with their orders. Use lookupOrder tool. Never guess.")
                .user(message)
                .tools(orderTools)
                .call()
                .content();
    }


    @GetMapping("/api/read")
    public CustomerRequest read(@RequestParam String message) {
        return chatClient.prompt()
                .system("Find the order ID and topic for this message")
                .user(message)
//                .tools(orderTools)
                .call()
                .entity(CustomerRequest.class);
    }



    @GetMapping("/api/agent")
    public String agent(@RequestParam String message) {
        return orderAgent.answer(message);
    }

    public enum Topic {
        ORDER,
        RETURN,
        PRODUCT,
        OTHER
    }

    public record CustomerRequest(String orderId, Topic topic) { }

}
