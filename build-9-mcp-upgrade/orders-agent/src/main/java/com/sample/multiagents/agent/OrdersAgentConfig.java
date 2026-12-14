package com.sample.multiagents.agent;

import org.a2aproject.sdk.server.agentexecution.AgentExecutor;
import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentInterface;
import org.a2aproject.sdk.spec.AgentSkill;
import org.springaicommunity.a2a.server.executor.DefaultAgentExecutor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class OrdersAgentConfig {
    private static final String INSTRUCTIONS = """
            You are the orders specialist for an online shop.
            You answer questions about order status and shipping.
            Always use the lookupOrder tool to get real order details. Never guess.
            If no order ID is given, ask for it.
            Only if the message also asks about something else, such as returns or products, don't answer that part. Just say you can't help with it here.
            You can only look things up and explain. Never offer to do something yourself, like cancelling an order or sending a label.
            Keep the answer short and friendly.
            """;

    // What this agent can do, advertises itself
    @Bean
    public AgentCard agentCard(@Value("${server.port}") int port) {
        return AgentCard.builder()
                .name("Orders Agent")
                .description("Answers questions about order status, " +
                        "tracking and shipping")
                .version("1.0.0")
                .supportedInterfaces(List.of
                        (new AgentInterface("JSONRPC",
                                "http://localhost:" + port + "/")))
                .capabilities(AgentCapabilities.builder().streaming(false)
                        .build())
                .defaultInputModes(List.of("text"))
                .defaultOutputModes(List.of("text"))
                .skills(List.of(AgentSkill.builder()
                        .id("order_status")
                        .name("Order status")
                        .description("Looks up an order and explains where it is")
                        .tags(List.of("orders", "shipping"))
                        .examples(List.of("Where is my order O-1001?"))
                        .build()))
                .build();
    }

    // When request comes, what happens
    @Bean
    public AgentExecutor agentExecutor(ChatClient.Builder chatClientBuilder,
                                       SyncMcpToolCallbackProvider mcpTools) {
        ChatClient chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS)
                .build();

        return new DefaultAgentExecutor(chatClient,
                ((chat, requestContext) -> {
                    String question = DefaultAgentExecutor
                            .extractTextFromMessage(requestContext.getMessage());


                    ToolCallback[] tools;
                    try {
                        tools = Arrays.stream(mcpTools.getToolCallbacks())
                                .filter(tool -> tool.getToolDefinition()
                                        .name().equals("lookupOrder"))
                                .toArray(ToolCallback[]::new);
                    } catch (Exception e) {
                        return "I can't look up order details right now, because the shop's " +
                                "server is not reachable";
                    }

                    return chat.prompt()
                            .user(question)
                            .tools((Object[]) tools)
                            .call()
                            .content();
                }));

    }
}
