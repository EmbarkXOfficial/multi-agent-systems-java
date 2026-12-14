package com.sample.multiagents.mcp;

import com.sample.multiagents.shop.CustomerTools;
import com.sample.multiagents.shop.OrderTools;
import com.sample.multiagents.shop.ProductTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class ShopMcpServerConfig {

    /*@Bean
    public ToolCallbackProvider shopTools(OrderTools orderTools,
                                          ProductTools productTools,
                                          CustomerTools customerTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(orderTools, productTools, customerTools)
                .build();
    }*/



    private static final Logger log = LoggerFactory.getLogger(ShopMcpServerConfig.class);

    @Bean
    public ToolCallbackProvider shopTools(OrderTools orderTools, ProductTools productTools, CustomerTools customerTools) {
        ToolCallback[] tools = MethodToolCallbackProvider.builder()
                .toolObjects(orderTools, productTools, customerTools)
                .build()
                .getToolCallbacks();

        // Wrap each tool so the console shows every call that arrives over MCP.
        return ToolCallbackProvider.from(Arrays.stream(tools)
                .map(LoggedTool::new)
                .toList());
    }

    private record LoggedTool(ToolCallback tool) implements ToolCallback {

        @Override
        public ToolDefinition getToolDefinition() {
            return tool.getToolDefinition();
        }

        @Override
        public String call(String input) {
            log.info("[MCP] {} called with {}", tool.getToolDefinition().name(), input);
            return tool.call(input);
        }

        @Override
        public String call(String input, ToolContext toolContext) {
            return call(input);
        }
    }
}
