package com.sample.multiagents.supervisor;

import org.a2aproject.sdk.A2A;
import org.a2aproject.sdk.client.Client;
import org.a2aproject.sdk.client.ClientEvent;
import org.a2aproject.sdk.client.MessageEvent;
import org.a2aproject.sdk.client.TaskEvent;
import org.a2aproject.sdk.client.config.ClientConfig;
import org.a2aproject.sdk.client.transport.jsonrpc.JSONRPCTransport;
import org.a2aproject.sdk.client.transport.jsonrpc.JSONRPCTransportConfig;
import org.a2aproject.sdk.spec.*;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

@Component
public class RemoteAgentClient {
    public AgentCard fetchCard(String agentUrl) throws Exception {
        return A2A.getAgentCard(agentUrl);
    }

    public String ask(String agentUrl, String question) throws Exception {
        AgentCard card = fetchCard(agentUrl);

        CompletableFuture<String> reply = new CompletableFuture<>();
        BiConsumer<ClientEvent, AgentCard> onReply = (event, agentCard) -> {
            if (event instanceof TaskEvent taskEvent) {
                reply.complete(textOf(taskEvent.getTask()));
            } else if (event instanceof MessageEvent messageEvent) {
                reply.complete(textOf(messageEvent.getMessage().parts()));
            }
        };

        Client client = Client.builder(card)
                .clientConfig(new ClientConfig.Builder()
                        .setStreaming(false)
                        .setAcceptedOutputModes(List.of("text"))
                        .build())
                .withTransport(JSONRPCTransport.class, new JSONRPCTransportConfig())
                .build();

        try {
            client.sendMessage(A2A.toUserMessage(question),
                    List.of(onReply),
                    reply::completeExceptionally);
            return reply.get(60, TimeUnit.SECONDS);
        } finally {
            client.close();
        }
    }

    private String textOf(Task task) {
        if (task.artifacts() != null && !task.artifacts().isEmpty()) {
            return task.artifacts().stream()
                    .map(Artifact::parts)
                    .map(this::textOf)
                    .collect(Collectors.joining("\n"));
        }
        return task.status().message() == null ? "" : textOf(task.status().message().parts());
    }

    private String textOf(List<Part<?>> parts) {
        return parts.stream()
                .filter(part -> part instanceof TextPart)
                .map(part -> ((TextPart) part).text())
                .collect(Collectors.joining("\n"));
    }
}
