package com.sample.multiagents.supervisor;

import org.a2aproject.sdk.spec.AgentCard;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorController {

    private final RemoteAgentClient remoteAgentClient;
    private final String ordersAgentUrl;
    private final String returnsAgentUrl;
    private final SupervisorAgent supervisorAgent;

    public SupervisorController(RemoteAgentClient remoteAgentClient,
                                @Value("${agents.orders.url}") String ordersAgentUrl,
                                @Value("${agents.returns.url}") String returnsAgentUrl, SupervisorAgent supervisorAgent) {
        this.remoteAgentClient = remoteAgentClient;
        this.ordersAgentUrl = ordersAgentUrl;
        this.returnsAgentUrl = returnsAgentUrl;
        this.supervisorAgent = supervisorAgent;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String message) {
        return supervisorAgent.handle(message);
    }

    @GetMapping("/agents")
    public Map<String, Object> agents() {
        Map<String, Object> cards = new LinkedHashMap<>();
        cards.put(ordersAgentUrl, cardOnError(ordersAgentUrl));
        cards.put(returnsAgentUrl, cardOnError(returnsAgentUrl));
        return cards;
    }

    private Object cardOnError(String url) {
        try {
            AgentCard card = remoteAgentClient.fetchCard(url);
            return Map.of("name", card.name(),
                    "description", card.description(),
                    "skills", card.skills());
        } catch (Exception e) {
            return "Not reachable: " + e.getMessage();
        }
    }
}
