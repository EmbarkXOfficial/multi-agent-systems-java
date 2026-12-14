package com.sample.multiagents.supervisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RemoteSpecialistTools {

    private static final Logger log = LoggerFactory.getLogger(RemoteSpecialistTools.class);

    private final RemoteAgentClient remoteAgentClient;
    private final String ordersAgentUrl;
    private final String returnsAgentUrl;

    public RemoteSpecialistTools(RemoteAgentClient remoteAgentClient,
                                 @Value("${agents.orders.url}") String ordersAgentUrl,
                                 @Value("${agents.returns.url}") String returnsAgentUrl) {
        this.remoteAgentClient = remoteAgentClient;
        this.ordersAgentUrl = ordersAgentUrl;
        this.returnsAgentUrl = returnsAgentUrl;
    }


    @Tool(description = "Ask the orders agent about order status, tracking, shipping or delivery")
    public String askOrdersAgent(@ToolParam(description = "The question, including any order id") String question) {
        log.info("ORDERS AGENT");
        return ask("orders", ordersAgentUrl, question);
    }


    @Tool(description = "Ask the returns agent whether an item can be returned, or about refunds and cancellations")
    public String askReturnsAgent(@ToolParam(description = "The question, including any order id") String question) {
        log.info("RETURNS AGENT");
        return ask("returns", ordersAgentUrl, question);
    }

    private String ask(String name, String url, String question) {
        try {
            return remoteAgentClient.ask(url, question);
        } catch (Exception e) {
            return "The " + name + " agent is unavailable right now." +
                    "Tell the customer to try again later for this part";
        }
    }


}
